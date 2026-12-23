package com.lockrion.corekit.tools.measurement

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lockrion.corekit.hub.readDeskSetting
import com.lockrion.corekit.hub.writeDeskSetting
import kotlin.math.*

data class MeasurementReading(val heading: Float? = null, val pitch: Float? = null, val roll: Float? = null, val accurate: Boolean = false)
@Composable expect fun measurementReading(mode: Int): MeasurementReading
@Composable expect fun pixelsPerMillimeter(): Float

@Composable fun MeasurementScreen(russian: Boolean, onBack: () -> Unit) {
    fun l(en: String, ru: String) = if (russian) ru else en
    var mode by remember { mutableStateOf(0) }
    val reading = measurementReading(mode)
    var zeroPitch by remember { mutableStateOf(0f) }
    var zeroRoll by remember { mutableStateOf(0f) }
    var scale by remember { mutableStateOf(readDeskSetting("ruler_scale")?.toFloatOrNull()?.takeIf { it.isFinite() }?.coerceIn(0.5f, 2f) ?: 1f) }
    var inches by remember { mutableStateOf(false) }
    var first by remember { mutableStateOf(0.1f) }
    var second by remember { mutableStateOf(0.8f) }
    val accent = MaterialTheme.colors.primary
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(l("Measurements", "Измерения"), russian, onBack)
        TabRow(selectedTabIndex = mode, backgroundColor = MaterialTheme.colors.surface, contentColor = MaterialTheme.colors.primary) { listOf(l("Compass", "Компас"), l("Level", "Уровень"), l("Ruler", "Линейка")).forEachIndexed { i, name -> Tab(selected = mode == i, onClick = { mode = i }, text = { Text(name) }) } }
        when (mode) {
            0 -> {
                val h = reading.heading
                if (h == null) Text(l("Compass sensor unavailable or waiting for data", "Компас недоступен или ожидает данные"))
                else {
                    val directions = if (russian) listOf("С","СВ","В","ЮВ","Ю","ЮЗ","З","СЗ") else listOf("N","NE","E","SE","S","SW","W","NW")
                    ModulePanel {
                    Text("${h.roundToInt() % 360}°  ${directions[((h + 22.5f) / 45f).toInt() % 8]}", fontSize = 36.sp, color = accent, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f)) {
                        val radius = maxWidth * .43f
                        Canvas(Modifier.fillMaxSize()) {
                            val r = size.minDimension * .43f
                            drawCircle(accent.copy(alpha = .06f), r)
                            drawCircle(accent, r, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                            drawCircle(accent.copy(alpha = .25f), r*.66f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                            for (i in 0 until 72) { val a = (i*5-h-90)*PI/180; val v = Offset(cos(a).toFloat(),sin(a).toFloat()); drawLine(accent,center+v*r*(if(i%9==0) .86f else .94f),center+v*r,1.dp.toPx()) }
                            val a = (-h-90)*PI/180; val v = Offset(cos(a).toFloat(),sin(a).toFloat()); val side = Offset(-v.y,v.x)*r*.10f
                            for (sign in listOf(1f,-1f)) { val path = Path().apply { moveTo(center.x+v.x*r*.62f*sign,center.y+v.y*r*.62f*sign); lineTo(center.x+side.x,center.y+side.y); lineTo(center.x-side.x,center.y-side.y); close() }; drawPath(path,if(sign>0) Color(0xFFF47786) else accent) }
                            drawCircle(accent,5.dp.toPx())
                        }
                        directions.forEachIndexed { i, label -> val a = (i*45-h-90)*PI/180; Text(label, Modifier.align(Alignment.Center).offset(x=radius*.76f*cos(a).toFloat(), y=radius*.76f*sin(a).toFloat()), color=if(i==0) Color(0xFFF47786) else accent, fontSize=13.sp) }
                    }
                    Text(if (reading.accurate) l("Sensor accuracy: sufficient", "Точность датчика: достаточная") else l("Sensor accuracy: low", "Точность датчика: низкая"), color = accent)
                    }
                    if (!reading.accurate) Text(l("Low accuracy: move the phone in a figure eight, away from metal.", "Низкая точность: двигайте телефон восьмёркой вдали от металла."))
                }
            }
            1 -> {
                val p = reading.pitch; val r = reading.roll
                if (p == null || r == null) Text(l("Level sensor unavailable or waiting for data", "Датчик уровня недоступен или ожидает данные"))
                else {
                    val x = ((r - zeroRoll + 180f) % 360f + 360f) % 360f - 180f; val y = p - zeroPitch
                    val good = abs(x) < 1f && abs(y) < 1f
                    ModulePanel {
                    Text("X: ${x.roundToInt()}°   Y: ${y.roundToInt()}°", fontSize = 30.sp)
                    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
                        val radius = size.minDimension * 0.42f
                        drawCircle(accent, radius, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                        drawLine(accent.copy(alpha=.35f),center-Offset(radius,0f),center+Offset(radius,0f))
                        drawLine(accent.copy(alpha=.35f),center-Offset(0f,radius),center+Offset(0f,radius))
                        drawCircle(accent, radius * 0.15f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                        val v = Offset((x / 30f).coerceIn(-1f,1f), (y / 30f).coerceIn(-1f,1f)); val length = sqrt(v.x*v.x+v.y*v.y).coerceAtLeast(1f)
                        drawCircle(if (good) Color.Green else accent, radius * 0.12f, center + v * (radius * 0.8f / length))
                    }
                    Canvas(Modifier.fillMaxWidth().height(38.dp)) {
                        drawRoundRect(accent.copy(alpha=.12f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(size.height/2))
                        drawLine(accent,Offset(size.width*.45f,0f),Offset(size.width*.45f,size.height))
                        drawLine(accent,Offset(size.width*.55f,0f),Offset(size.width*.55f,size.height))
                        drawCircle(if(good) Color.Green else accent,size.height*.36f,Offset(size.width*(.5f+x.coerceIn(-30f,30f)/75f),size.height/2))
                    }
                    Row { Button(onClick = { zeroPitch = p; zeroRoll = r }) { Text(l("Set zero", "Обнулить")) }; TextButton(onClick = { zeroPitch = 0f; zeroRoll = 0f }) { Text(l("Reset", "Сброс")) } }
                    }
                }
            }
            2 -> {
                val px = pixelsPerMillimeter() * scale
                Row { TextButton(onClick = { inches = false }) { Text(if (!inches) "● mm / cm" else "mm / cm") }; TextButton(onClick = { inches = true }) { Text(if (inches) "● in" else "in") } }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val width = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toPx() }
                    val mm = abs(second-first)*width/px
                    Column {
                        Text(if (inches) "${(mm/25.4f*100).roundToInt()/100f} in" else "${(mm*10).roundToInt()/10f} mm / ${(mm).roundToInt()/10f} cm", fontSize = 26.sp)
                        Canvas(Modifier.fillMaxWidth().height(100.dp).pointerInput(Unit) { var dragFirst = true; detectDragGestures(onDragStart = { point -> val v=point.x/size.width; dragFirst=abs(v-first)<abs(v-second) }) { change, _ -> val v=(change.position.x/size.width).coerceIn(0f,1f); if(dragFirst) first=v else second=v; change.consume() } }) {
                            val step = px * if (inches) 25.4f/16f else 1f
                            val count = (size.width / step).toInt().coerceIn(0, 2000)
                            for (i in 0..count) { val major = i % (if (inches) 16 else 10) == 0; drawLine(accent, Offset(i*step,0f), Offset(i*step,size.height * if (major) 0.65f else 0.3f), 1.dp.toPx()) }
                            drawRect(accent.copy(alpha=.12f), Offset(min(first,second)*size.width,0f), androidx.compose.ui.geometry.Size(abs(second-first)*size.width,size.height))
                            for (marker in listOf(first,second)) { drawLine(accent, Offset(marker*size.width,0f), Offset(marker*size.width,size.height), 2.dp.toPx()); drawCircle(accent,7.dp.toPx(),Offset(marker*size.width,size.height*.8f)) }
                        }
                    }
                }
                Text(l("Marker A", "Маркер A")); Slider(first, { first = it })
                Text(l("Marker B", "Маркер B")); Slider(second, { second = it })
                Text(l("Calibration: compare ticks with a physical ruler", "Калибровка: сравните деления с настоящей линейкой"))
                Slider(scale, { scale = it }, valueRange = 0.5f..2f, onValueChangeFinished = { writeDeskSetting("ruler_scale", scale.toString()) })
                TextButton(onClick = { scale = 1f; writeDeskSetting("ruler_scale", "1.0") }) { Text(l("Reset calibration", "Сброс калибровки")) }
            }
        }
        Text(l("Approximate household measurements", "Приблизительные бытовые измерения"), fontSize = 12.sp)
    }
}
