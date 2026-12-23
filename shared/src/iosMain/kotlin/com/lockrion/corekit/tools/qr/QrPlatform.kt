package com.lockrion.corekit.tools.qr
import androidx.compose.runtime.Composable
import androidx.compose.material.Text
actual fun encodeQr(text: String): List<List<Boolean>>? = null
@Composable actual fun QrScanActions(russian: Boolean, onResult: (String) -> Unit, onError: (String) -> Unit) { Text(if (russian) "Сканирование пока недоступно на iOS" else "Scanning is not yet available on iOS") }
@Composable actual fun QrExportActions(text: String, russian: Boolean, onError: (String) -> Unit) {}
