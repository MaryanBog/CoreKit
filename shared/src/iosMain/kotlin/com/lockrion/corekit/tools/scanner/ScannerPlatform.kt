package com.lockrion.corekit.tools.scanner
import androidx.compose.runtime.Composable
import androidx.compose.material.Text
@Composable actual fun ScannerContent(russian: Boolean) { Text(if (russian) "Сканер пока доступен только на Android" else "Scanner is currently Android only") }
