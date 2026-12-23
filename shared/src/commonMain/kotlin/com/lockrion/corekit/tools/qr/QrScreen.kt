package com.lockrion.corekit.tools.qr

import androidx.compose.foundation.Canvas
import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

expect fun encodeQr(text: String): List<List<Boolean>>?
@Composable expect fun QrScanActions(russian: Boolean, onResult: (String) -> Unit, onError: (String) -> Unit)
@Composable expect fun QrExportActions(text: String, russian: Boolean, onError: (String) -> Unit)

@Composable
fun QrScreen(russian: Boolean, onBack: () -> Unit) {
    fun l(en: String, ru: String) = if (russian) ru else en
    var create by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val matrix = remember(input, create) { if (create && input.isNotBlank() && input.length <= 2000) encodeQr(input) else null }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(l("QR Tools", "QR-коды"), russian, onBack)
        TabRow(selectedTabIndex = if (create) 1 else 0, backgroundColor = MaterialTheme.colors.surface, contentColor = MaterialTheme.colors.primary) {
            Tab(selected = !create, onClick = { create = false; error = "" }, text = { Text(l("Scan", "Сканировать")) })
            Tab(selected = create, onClick = { create = true; error = "" }, text = { Text(l("Create", "Создать")) })
        }
        if (create) {
            OutlinedTextField(input, { input = it.take(2000); error = "" }, label = { Text(l("Text or URL", "Текст или ссылка")) }, modifier = Modifier.fillMaxWidth())
            if (matrix != null && matrix.isNotEmpty()) {
                Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) {
                    drawRect(Color.White)
                    val cell = size.minDimension / matrix.size
                    matrix.forEachIndexed { y, row -> row.forEachIndexed { x, dark -> if (dark) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell, cell)) } }
                }
                QrExportActions(input, russian) { error = it }
            } else if (input.isNotBlank()) Text(l("QR unavailable or content too long", "QR недоступен или текст слишком длинный"))
        } else {
            ModulePanel {
                val accent = MaterialTheme.colors.primary
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(210.dp)) {
                        val inset = size.width * .08f; val edge = size.width - inset; val arm = size.width * .18f
                        for (x in listOf(inset, edge)) for (y in listOf(inset, edge)) {
                            drawLine(accent, Offset(x,y), Offset(x + if (x == inset) arm else -arm,y), 3.dp.toPx())
                            drawLine(accent, Offset(x,y), Offset(x,y + if (y == inset) arm else -arm), 3.dp.toPx())
                        }
                        drawLine(accent.copy(alpha = .5f), Offset(inset,size.height/2), Offset(edge,size.height/2), 1.dp.toPx())
                    }
                    Text("QR", color = accent, fontSize = 40.sp)
                }
                Text(l("Scan a QR code or barcode", "Сканируйте QR-код или штрихкод"), modifier = Modifier.align(Alignment.CenterHorizontally))
                QrScanActions(russian, { result = it; error = "" }, { error = it })
            }
            if (result.isNotEmpty()) {
                ModulePanel { Text(l("SCAN RESULT", "РЕЗУЛЬТАТ"), color = MaterialTheme.colors.primary); Text(result) }
                TextButton(onClick = { clipboard.setText(AnnotatedString(result)) }) { Text(l("Copy", "Копировать")) }
                TextButton(onClick = { result = "" }) { Text(l("Clear", "Очистить")) }
            }
        }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colors.error)
    }
}
