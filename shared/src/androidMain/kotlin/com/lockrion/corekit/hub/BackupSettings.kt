package com.lockrion.corekit.hub

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lockrion.corekit.tools.clock.*
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_BACKUP = 16 * 1024 * 1024
private val fixedKeys = setOf("language", "compact", "order", "hidden", "calcHistory", "clockDuration", "clockAlarms", "clock12h", "notesV1", "calendarV1", "converterPreview", "converterGroup", "converterFavorites", "ruler_scale", "passwordLength", "passwordTypes", "passwordExclude", "randomizerList")
private fun allowed(key: String) = key in fixedKeys || key.matches(Regex("converter(From|To)[0-9]{1,2}|converterRate[0-9]{1,2}:[0-9]{1,2}:[0-9]{1,2}"))
private fun preferences(context: Context) = context.getSharedPreferences("corekit_desk", Context.MODE_PRIVATE)
private fun encode(context: Context): ByteArray {
    val values = JSONObject()
    preferences(context).all.forEach { (key, value) -> if (allowed(key) && value is String) values.put(key, value) }
    return JSONObject().put("format", "CoreKit").put("version", 1).put("settings", values).toString().toByteArray(Charsets.UTF_8).also { require(it.size <= MAX_BACKUP) }
}
private fun decode(bytes: ByteArray): Map<String, String> {
    val root = JSONObject(bytes.toString(Charsets.UTF_8))
    require(root.getString("format") == "CoreKit" && root.getInt("version") == 1)
    val values = root.getJSONObject("settings")
    return values.keys().asSequence().associateWith { key -> require(allowed(key)); values.get(key) as String }.also { require(it.isNotEmpty()) }
}

@Composable
actual fun BackupSettings(russian: Boolean, onRestored: () -> Unit) {
    fun l(en: String, ru: String) = if (russian) ru else en
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<Map<String, String>?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) { busy = true; scope.launch {
            val ok = runCatching { withContext(Dispatchers.IO) { val bytes = encode(context); context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) } ?: error("Output unavailable") } }.isSuccess
            busy = false; message = if (ok) l("Backup saved", "Копия сохранена") else l("Backup failed", "Ошибка создания копии")
        } }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { busy = true; scope.launch {
            val result = runCatching { withContext(Dispatchers.IO) {
                val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192)
                    while (true) { val n = input.read(buffer); if (n < 0) break; require(out.size() + n <= MAX_BACKUP); out.write(buffer, 0, n) }; out.toByteArray()
                } ?: error("Input unavailable")
                decode(bytes)
            } }
            busy = false; pending = result.getOrNull(); if (pending == null) message = l("Invalid backup", "Некорректная резервная копия")
        } }
    }
    Text(l("Data & privacy", "Данные и конфиденциальность"), color = MaterialTheme.colors.primary)
    Text(l("Backup includes settings, notes, calendar, alarms and calculation history. Audio and scanned files are not included. The file is not encrypted.", "Копия включает настройки, заметки, календарь, будильники и историю вычислений. Аудио и сканы не включены. Файл не зашифрован."))
    TextButton(enabled = !busy, onClick = { export.launch("CoreKit-backup.json") }) { Text(l("Export backup", "Создать резервную копию")) }
    TextButton(enabled = !busy, onClick = { restore.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }) { Text(l("Restore backup", "Восстановить из копии")) }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (message.isNotEmpty()) Text(message)
    pending?.let { values -> AlertDialog(onDismissRequest = { pending = null }, title = { Text(l("Restore backup?", "Восстановить копию?")) }, text = { Text(l("Current backed-up data will be replaced. Audio and scans will remain unchanged. Active timer will stop.", "Текущие данные из копии будут заменены. Аудио и сканы останутся без изменений. Активный таймер остановится.")) }, confirmButton = { TextButton(onClick = {
        pending = null
        val old = loadClockAlarms()
        val prefs = preferences(context)
        val edit = prefs.edit(); prefs.all.keys.filter(::allowed).forEach { edit.remove(it) }; values.forEach { (k,v) -> edit.putString(k,v) }
        if (edit.commit()) {
            old.forEach { cancelSystemAlarm(it.id) }; cancelTimer(); loadClockAlarms().filter { it.isEnabled }.forEach { runCatching { scheduleSystemAlarm(it) } }; onRestored()
        } else message = l("Restore failed", "Ошибка восстановления")
    }) { Text(l("Restore", "Восстановить")) } }, dismissButton = { TextButton(onClick = { pending = null }) { Text(l("Cancel", "Отмена")) } }) }
}
