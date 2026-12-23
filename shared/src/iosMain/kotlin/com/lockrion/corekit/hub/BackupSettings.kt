package com.lockrion.corekit.hub

import androidx.compose.material.Text
import androidx.compose.runtime.Composable

@Composable
actual fun BackupSettings(russian: Boolean, onRestored: () -> Unit) {
    Text(if (russian) "Резервное копирование пока доступно только на Android." else "Backup is currently available on Android only.")
}
