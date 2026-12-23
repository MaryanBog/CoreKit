package com.lockrion.corekit.tools.flashlight

import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.sp
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> if (baseContext === this) null else baseContext.activity()
    else -> null
}

@Composable actual fun FlashlightContent(russian: Boolean) {
    fun l(en: String, ru: String) = if (russian) ru else en
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    val camera = remember(manager) { runCatching { manager.cameraIdList.firstOrNull { manager.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true } }.getOrNull() }
    val maxStrength = remember(camera) { if (Build.VERSION.SDK_INT >= 33 && camera != null) runCatching { manager.getCameraCharacteristics(camera).get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1 }.getOrDefault(1) else 1 }
    var mode by remember { mutableStateOf(0) }
    var strength by remember { mutableStateOf(1f) }
    var brightness by remember { mutableStateOf(1f) }
    var error by remember { mutableStateOf(false) }
    fun torch(on: Boolean) {
        if (camera == null) return
        if (on && Build.VERSION.SDK_INT >= 33 && maxStrength > 1) manager.turnOnTorchWithStrengthLevel(camera, strength.toInt().coerceIn(1, maxStrength))
        else manager.setTorchMode(camera, on)
    }
    DisposableEffect(camera) { onDispose { runCatching { torch(false) } } }
    LaunchedEffect(mode, strength) {
        error = false
        if (camera == null) return@LaunchedEffect
        try {
            when (mode) {
                1 -> { torch(true); try { kotlinx.coroutines.awaitCancellation() } finally { runCatching { torch(false) } } }
                2 -> { try { while (true) {
                    for (length in listOf(1,1,1,3,3,3,1,1,1)) {
                        torch(true); delay(length * 250L); torch(false); delay(250L)
                    }
                    delay(1500L)
                } } finally { runCatching { torch(false) } } }
                else -> torch(false)
            }
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) { error = true; mode = 0 }
    }
    val window = context.activity()?.window
    DisposableEffect(window, mode == 3) {
        val original = window?.attributes?.screenBrightness
        onDispose { if (original != null && window != null) window.attributes = window.attributes.apply { screenBrightness = original } }
    }
    SideEffect { if (mode == 3 && window != null) window.attributes = window.attributes.apply { screenBrightness = brightness } }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (camera == null) Text(l("No camera flash available", "Вспышка недоступна"))
        if (error) Text(l("Flash unavailable", "Не удалось включить вспышку"))
        val accent = MaterialTheme.colors.primary
        ModulePanel {
            Text(if (mode == 1) l("FLASHLIGHT ON", "ФОНАРИК ВКЛЮЧЁН") else l("FLASHLIGHT OFF", "ФОНАРИК ВЫКЛЮЧЕН"), Modifier.align(Alignment.CenterHorizontally), color = accent)
            Canvas(Modifier.align(Alignment.CenterHorizontally).size(190.dp).clickable(enabled = camera != null) { mode = if (mode == 1) 0 else 1 }) {
                val r = size.minDimension / 2
                drawCircle(accent.copy(alpha = if (mode == 1) .20f else .04f), r)
                drawCircle(accent.copy(alpha = .12f), r * .86f)
                drawCircle(accent, r * .72f, style = Stroke(2.dp.toPx()))
                val d = r * .72f
                drawArc(accent, -55f, 290f, false, center - Offset(d/2,d/2), Size(d,d), style = Stroke(6.dp.toPx(), cap = StrokeCap.Round))
                drawLine(accent, center - Offset(0f,d*.65f), center, 6.dp.toPx(), StrokeCap.Round)
            }
            TextButton(onClick = { mode = if (mode == 1) 0 else 1 }, enabled = camera != null, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(if (mode == 1) l("Turn off", "Выключить") else l("Tap to turn on", "Включить")) }
        }
        ModulePanel {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(l("Flash brightness", "Яркость вспышки")); Text(if (maxStrength > 1) "${strength.toInt()*100/maxStrength}%" else "100%", color = accent) }
            if (maxStrength > 1) Slider(value = strength, onValueChange = { strength = it }, valueRange = 1f..maxStrength.toFloat(), steps = (maxStrength - 2).coerceAtLeast(0))
            else Text(l("Fixed brightness on this device", "Фиксированная яркость устройства"))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { mode = if (mode == 2) 0 else 2 }, enabled = camera != null, modifier = Modifier.weight(1f).height(76.dp)) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("SOS", fontSize = 22.sp); Text(if (mode == 2) l("Stop", "Стоп") else l("Signal", "Сигнал")) } }
            OutlinedButton(onClick = { mode = if (mode == 3) 0 else 3 }, modifier = Modifier.weight(1f).height(76.dp)) { Text(if (mode == 3) l("Screen off", "Выключить экранный свет") else l("Screen light", "Свет экрана")) }
        }
        if (mode == 3) { Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 0.1f..1f); Box(Modifier.fillMaxWidth().weight(1f).background(Color.White)) }
    }
}
