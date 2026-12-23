package com.lockrion.corekit.tools.flashlight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
@Composable actual fun FlashlightContent(russian: Boolean) {
    var enabled by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Text(if (russian) "Вспышка пока доступна только на Android" else "Camera flash is currently Android only")
        Button(onClick = { enabled = !enabled }) { Text(if (russian) "Свет экрана" else "Screen light") }
        if (enabled) Box(Modifier.fillMaxWidth().weight(1f).background(Color.White))
    }
}
