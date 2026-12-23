package com.lockrion.corekit.tools.recorder
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
@Composable actual fun RecorderContent(russian: Boolean) {
    Text(if (russian) "Диктофон пока доступен только на Android" else "Recorder is currently available on Android only")
}
