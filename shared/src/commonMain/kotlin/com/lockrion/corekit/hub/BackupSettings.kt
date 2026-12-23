package com.lockrion.corekit.hub

import androidx.compose.runtime.Composable

@Composable
expect fun BackupSettings(russian: Boolean, onRestored: () -> Unit)
