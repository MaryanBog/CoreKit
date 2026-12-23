package com.lockrion.corekit.tools.recorder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.media.MediaPlayer
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.sp
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.io.File
import java.util.UUID

@Composable actual fun RecorderContent(russian: Boolean) {
    fun l(en: String, ru: String) = if (russian) ru else en
    val context = LocalContext.current
    val directory = remember { File(context.filesDir, "recordings").apply { mkdirs() } }
    fun scan() = directory.listFiles()?.filter { it.extension == "m4a" && it.length() > 0 }?.sortedByDescending { it.lastModified() }.orEmpty()
    var files by remember { mutableStateOf(scan()) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var pending by remember { mutableStateOf<File?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf<File?>(null) }
    var paused by remember { mutableStateOf(false) }
    var amplitudes by remember { mutableStateOf(List(40) { 0f }) }
    var elapsed by remember { mutableStateOf(0L) }
    var started by remember { mutableStateOf(0L) }
    var accumulated by remember { mutableStateOf(0L) }
    var high by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var rename by remember { mutableStateOf<File?>(null) }
    var name by remember { mutableStateOf("") }
    var delete by remember { mutableStateOf<File?>(null) }
    var position by remember { mutableStateOf(0) }
    var duration by remember { mutableStateOf(0) }
    fun stopPlayer() { player?.release(); player = null; playing = null; position = 0; duration = 0 }
    fun stopRecording() {
        val r = recorder ?: return
        val f = pending
        val ok = runCatching { r.stop() }.isSuccess
        r.release(); recorder = null; pending = null; paused = false
        if (ok && f != null) {
            val target = File(directory, "Recording-${System.currentTimeMillis()}.m4a")
            if (!f.renameTo(target)) message = l("Could not finalize recording", "Не удалось завершить запись")
        } else { f?.delete(); message = l("Recording too short or failed", "Запись слишком короткая или не удалась") }
        files = scan()
    }
    fun startRecording() {
        if (recorder != null) return
        stopPlayer(); message = ""
        val f = File(directory, "${UUID.randomUUID()}.pending")
        @Suppress("DEPRECATION") val r = MediaRecorder()
        runCatching {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(if (high) 192000 else 96000)
            r.setAudioSamplingRate(44100)
            r.setOutputFile(f.absolutePath); r.prepare(); r.start()
        }.onSuccess { amplitudes = List(40) { 0f }; pending = f; recorder = r; paused = false; accumulated = 0; elapsed = 0; started = SystemClock.elapsedRealtime() }
         .onFailure { r.release(); f.delete(); message = l("Microphone unavailable", "Микрофон недоступен") }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording() else message = l("Microphone permission denied", "Нет разрешения на микрофон")
    }
    DisposableEffect(Unit) { onDispose { stopRecording(); stopPlayer() } }
    LaunchedEffect(recorder, paused) {
        while (recorder != null && !paused) { elapsed = accumulated + SystemClock.elapsedRealtime() - started; amplitudes = amplitudes.drop(1) + (runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0) / 32767f).coerceIn(0f,1f); delay(100) }
    }
    LaunchedEffect(player) {
        while (player != null) { position = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0); delay(200) }
    }
    fun time(ms: Long) = "%02d:%02d".format(ms / 60000, ms / 1000 % 60)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ModulePanel {
            val accent = MaterialTheme.colors.primary
            Text(if (recorder == null) l("READY TO RECORD", "ГОТОВ К ЗАПИСИ") else if (paused) l("PAUSED", "ПАУЗА") else l("RECORDING", "ЗАПИСЬ"), modifier = Modifier.align(Alignment.CenterHorizontally), color = accent)
            Text("%02d:%02d:%02d".format(elapsed / 3600000, elapsed / 60000 % 60, elapsed / 1000 % 60), modifier = Modifier.align(Alignment.CenterHorizontally), fontSize = 38.sp, color = accent)
            Canvas(Modifier.fillMaxWidth().height(64.dp)) {
                amplitudes.forEachIndexed { i, level ->
                    val x = (i + .5f) * size.width / amplitudes.size
                    val h = maxOf(2.dp.toPx(), level * size.height / 2)
                    drawLine(accent, Offset(x,size.height/2-h), Offset(x,size.height/2+h), 3.dp.toPx())
                }
            }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (recorder == null) Button(modifier = Modifier.size(88.dp), shape = CircleShape, contentPadding = PaddingValues(0.dp), onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startRecording() else permission.launch(Manifest.permission.RECORD_AUDIO)
            }) { Text(l("Record", "Запись")) }
            else {
                Button(onClick = {
                    runCatching {
                        if (paused) { recorder?.resume(); started = SystemClock.elapsedRealtime(); paused = false }
                        else { recorder?.pause(); accumulated += SystemClock.elapsedRealtime() - started; elapsed = accumulated; paused = true }
                    }.onFailure { message = l("Recording control failed", "Ошибка управления записью") }
                }) { Text(if (paused) l("Resume", "Продолжить") else l("Pause", "Пауза")) }
                Spacer(Modifier.width(8.dp)); Button(onClick = { stopRecording() }) { Text(l("Stop", "Стоп")) }
            }
        }
        }
        ModulePanel { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(l("High quality", "Высокое качество"), Modifier.weight(1f)); Switch(high, { high = it }, enabled = recorder == null) } }
        Text(l("Recordings", "Записи"), color = MaterialTheme.colors.primary, fontSize = 18.sp)
        OutlinedTextField(query, { query = it }, label = { Text(l("Search", "Поиск")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (message.isNotEmpty()) Text(message, color = MaterialTheme.colors.error)
        if (playing != null && duration > 0) {
            Text("${time(position.toLong())} / ${time(duration.toLong())}")
            Slider(position.toFloat().coerceIn(0f, duration.toFloat()), { position = it.toInt(); player?.seekTo(position) }, valueRange = 0f..duration.toFloat())
        }
        if (files.isEmpty()) Text(l("No recordings yet", "Записей пока нет"), modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(files.filter { it.nameWithoutExtension.contains(query, ignoreCase = true) }, key = { it.name }) { file ->
                Text(file.nameWithoutExtension, style = MaterialTheme.typography.subtitle1)
                Text("${file.length() / 1024} KB")
                Row {
                    TextButton(enabled = recorder == null, onClick = {
                        if (playing == file) stopPlayer() else {
                            stopPlayer()
                            val p = MediaPlayer()
                            runCatching { p.setDataSource(file.absolutePath); p.prepare(); p.setOnCompletionListener { stopPlayer() }; p.start(); duration = p.duration; playing = file; player = p }
                                .onFailure { p.release(); message = l("Playback failed", "Ошибка воспроизведения") }
                        }
                    }) { Text(if (playing == file) l("Stop", "Стоп") else l("Play", "Играть")) }
                    TextButton(onClick = { rename = file; name = file.nameWithoutExtension }) { Text(l("Rename", "Имя")) }
                    TextButton(onClick = {
                        runCatching {
                            val uri = FileProvider.getUriForFile(context, context.packageName + ".recordings", file)
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "audio/mp4"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }, null))
                        }.onFailure { message = l("Share failed", "Не удалось поделиться") }
                    }) { Text(l("Share", "Отправить")) }
                    TextButton(onClick = { delete = file }) { Text(l("Delete", "Удалить")) }
                }
                Divider()
            }
        }
    }
    rename?.let { file -> AlertDialog(onDismissRequest = { rename = null }, title = { Text(l("Rename", "Переименовать")) }, text = { OutlinedTextField(name, { name = it.take(100) }, singleLine = true) }, confirmButton = { TextButton(onClick = {
        val clean = name.trim(); val target = File(directory, "$clean.m4a")
        if (clean.isNotEmpty() && clean.none { it == '/' || it == '\\' || it.isISOControl() } && !target.exists()) { if (playing == file) stopPlayer(); if (file.renameTo(target)) { files = scan(); rename = null } else message = l("Rename failed", "Ошибка переименования") }
        else { message = l("Invalid or duplicate name", "Недопустимое или повторное имя"); rename = null }
    }) { Text("OK") } }, dismissButton = { TextButton(onClick = { rename = null }) { Text(l("Cancel", "Отмена")) } }) }
    delete?.let { file -> AlertDialog(onDismissRequest = { delete = null }, title = { Text(l("Delete recording?", "Удалить запись?")) }, confirmButton = { TextButton(onClick = { if (playing == file) stopPlayer(); if (!file.delete()) message = l("Delete failed", "Ошибка удаления"); files = scan(); delete = null }) { Text(l("Delete", "Удалить")) } }, dismissButton = { TextButton(onClick = { delete = null }) { Text(l("Cancel", "Отмена")) } }) }
}
