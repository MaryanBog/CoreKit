package com.lockrion.corekit.tools.scanner

import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.UUID

class ScanFileProvider : FileProvider()

@Composable actual fun ScannerContent(russian: Boolean) {
    fun l(en: String, ru: String) = if (russian) ru else en
    val context = LocalContext.current
    val dir = remember { File(context.filesDir, "scans").apply { mkdirs() } }
    val draft = remember { File(dir, "draft").apply { mkdirs() } }
    fun saved() = dir.listFiles()?.filter { it.isFile && it.extension in listOf("pdf", "jpg") }?.sortedByDescending { it.lastModified() }.orEmpty()
    var documents by remember { mutableStateOf(saved()) }
    val pages = remember { mutableStateListOf<File>().apply { addAll(draft.listFiles()?.filter { it.extension == "jpg" }?.sortedBy { it.name }.orEmpty()) } }
    var tab by remember { mutableStateOf(0) }
    var exportFormat by remember { mutableStateOf<Boolean?>(null) }
    val accent = MaterialTheme.colors.primary
    var message by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf(85) }
    var pending by remember { mutableStateOf<File?>(null) }
    var deleting by remember { mutableStateOf<File?>(null) }
    fun fail() { message = l("Operation failed", "Не удалось выполнить операцию") }
    fun uri(file: File) = FileProvider.getUriForFile(context, context.packageName + ".scans", file)
    fun append(bitmap: Bitmap) {
        val file = File(draft, "${System.currentTimeMillis()}-${UUID.randomUUID()}.jpg")
        try { file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)) }; pages.add(file) } catch (e: Exception) { file.delete(); fail() } finally { bitmap.recycle() }
    }
    fun decode(source: android.net.Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2400) sample *= 2
        return context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) } ?: error("Image unavailable")
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { source -> if (source != null) runCatching { append(decode(source)) }.onFailure { fail() } }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        pending?.let { file -> if (ok) runCatching { append(decode(uri(file))) }.onFailure { fail() }; file.delete() }; pending = null
    }
    fun transform(index: Int, rotate: Boolean) {
        runCatching {
            val old = pages[index]; val source = BitmapFactory.decodeFile(old.absolutePath) ?: error("Image unavailable")
            val result = if (rotate) Bitmap.createBitmap(source, 0, 0, source.width, source.height, Matrix().apply { postRotate(90f) }, true) else Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888).apply { Canvas(this).drawBitmap(source, 0f, 0f, Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }) }) }
            val file = File(draft, "${System.currentTimeMillis()}-${UUID.randomUUID()}.jpg")
            try { file.outputStream().use { check(result.compress(Bitmap.CompressFormat.JPEG, 95, it)) }; pages[index] = file; old.delete() } finally { if (result !== source) result.recycle(); source.recycle() }
        }.onFailure { fail() }
    }
    fun export(pdf: Boolean) {
        if (pages.isEmpty()) return
        val name = title.trim().replace(Regex("[^\\p{L}\\p{N} _-]"), "_").take(80).ifBlank { "Scan-${System.currentTimeMillis()}" }
        val target = File(dir, "$name.${if (pdf) "pdf" else "jpg"}")
        if (target.exists()) { message = l("Name already exists", "Имя уже существует"); return }
        runCatching {
            if (pdf) {
                val doc = PdfDocument()
                try {
                    pages.forEachIndexed { index, file ->
                        val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: error("Image unavailable")
                        try {
                            val w = 595; val h = (w.toDouble() * bitmap.height / bitmap.width).toInt().coerceIn(1, 2000)
                            val page = doc.startPage(PdfDocument.PageInfo.Builder(w, h, index + 1).create())
                            page.canvas.drawBitmap(bitmap, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG)); doc.finishPage(page)
                        } finally { bitmap.recycle() }
                    }
                    target.outputStream().use { doc.writeTo(it) }
                } finally { doc.close() }
            } else {
                val bitmap = BitmapFactory.decodeFile(pages.first().absolutePath) ?: error("Image unavailable")
                try { target.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it)) } } finally { bitmap.recycle() }
            }
            documents = saved(); message = l("Saved", "Сохранено")
        }.onFailure { target.delete(); fail() }
    }
    fun send(file: File, share: Boolean) { runCatching {
        val type = if (file.extension == "pdf") "application/pdf" else "image/jpeg"
        val intent = if (share) Intent(Intent.ACTION_SEND).apply { this.type = type; putExtra(Intent.EXTRA_STREAM, uri(file)) } else Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri(file), type) }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); context.startActivity(Intent.createChooser(intent, null))
    }.onFailure { fail() } }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TabRow(tab, backgroundColor=MaterialTheme.colors.surface, contentColor=accent) { listOf(l("New scan","Новый скан"),l("Documents","Документы")).forEachIndexed { i,label -> Tab(tab==i,{tab=i},text={Text(label)}) } } }
        if(tab==0) {
        item {
            ModulePanel {
                Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                    val w=size.width*.34f; val h=size.height*.78f; val origin=center-Offset(w/2,h/2)
                    drawRect(accent.copy(alpha=.10f),origin,Size(w,h)); drawRect(accent,origin,Size(w,h),style=Stroke(2.dp.toPx()))
                    for(i in 1..6) drawLine(accent.copy(alpha=.6f),origin+Offset(w*.15f,h*i/8),origin+Offset(w*.85f,h*i/8),2.dp.toPx())
                    drawLine(accent,Offset(size.width*.12f,center.y),Offset(size.width*.88f,center.y),1.dp.toPx())
                }
                Text(l("Scan a document","Сканировать документ"),Modifier.align(Alignment.CenterHorizontally),fontSize=20.sp)
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { runCatching { val file = File(dir, "capture-${UUID.randomUUID()}.tmp"); pending = file; camera.launch(uri(file)) }.onFailure { pending?.delete(); pending = null; fail() } },modifier=Modifier.fillMaxWidth().height(48.dp)) { Text(l("Open camera", "Открыть камеру")) }
            OutlinedButton(onClick = { gallery.launch("image/*") },modifier=Modifier.fillMaxWidth()) { Text(l("Import from gallery", "Импорт из галереи")) }
            Text(l("Current document · ${pages.size} pages", "Текущий документ · ${pages.size} стр."),color=accent)
            if(pages.isEmpty()) ModulePanel { Text(l("Add pages to create a document","Добавьте страницы документа")) }
        }
        itemsIndexed(pages, key = { _, file -> file.name }) { index, file ->
            val preview = remember(file) { BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = 4 }) }
            DisposableEffect(preview) { onDispose { preview?.recycle() } }
            Row { if (preview != null) Image(preview.asImageBitmap(), null, Modifier.size(90.dp)); Column { Text("${index + 1}"); Row { TextButton(onClick = { transform(index, true) }) { Text("↻") }; TextButton(onClick = { transform(index, false) }) { Text("B/W") }; TextButton(enabled = index > 0, onClick = { val previous = pages[index - 1]; pages[index - 1] = file; pages[index] = previous }) { Text("↑") }; TextButton(onClick = { pages.removeAt(index); file.delete() }) { Text("×") } } } }
        }
        item { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) { Button(enabled=pages.isNotEmpty(),onClick={exportFormat=true},modifier=Modifier.weight(1f)){Text("PDF")}; OutlinedButton(enabled=pages.size==1,onClick={exportFormat=false},modifier=Modifier.weight(1f)){Text("JPEG")} } }
        } else {
        item { OutlinedTextField(query,{query=it},label={Text(l("Search documents","Поиск документов"))},modifier=Modifier.fillMaxWidth(),singleLine=true); if(documents.isEmpty()) ModulePanel { Text(l("No saved documents","Нет сохранённых документов")) } }
        itemsIndexed(documents.filter { it.name.contains(query, true) }, key = { _, file -> file.name }) { _, file ->
            Text(file.name); Row { TextButton(onClick = { send(file, false) }) { Text(l("Open", "Открыть")) }; TextButton(onClick = { send(file, true) }) { Text(l("Share", "Поделиться")) }; TextButton(onClick = { deleting = file }) { Text(l("Delete", "Удалить")) } }; Divider()
        }
        }
        item { if(message.isNotBlank()) Text(message) }
    }
    exportFormat?.let { pdf -> AlertDialog(onDismissRequest={exportFormat=null},title={Text(l("Save document","Сохранить документ"))},text={Column { OutlinedTextField(title,{title=it},label={Text(l("Document name","Имя документа"))},singleLine=true); if(!pdf){Text(l("JPEG quality: $quality","Качество JPEG: $quality"));Slider(quality.toFloat(),{quality=it.toInt()},valueRange=50f..100f)} }},confirmButton={TextButton(onClick={export(pdf);exportFormat=null}){Text(l("Save","Сохранить"))}},dismissButton={TextButton(onClick={exportFormat=null}){Text(l("Cancel","Отмена"))}}) }
    deleting?.let { file -> AlertDialog(onDismissRequest = { deleting = null }, title = { Text(l("Delete document?", "Удалить документ?")) }, confirmButton = { TextButton(onClick = { if (!file.delete()) fail(); documents = saved(); deleting = null }) { Text(l("Delete", "Удалить")) } }, dismissButton = { TextButton(onClick = { deleting = null }) { Text(l("Cancel", "Отмена")) } }) }
}
