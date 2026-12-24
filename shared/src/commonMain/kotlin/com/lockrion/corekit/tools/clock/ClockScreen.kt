package com.lockrion.corekit.tools.clock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lockrion.corekit.platform.getRealDateTimeInfo
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterialApi::class, ExperimentalResourceApi::class)
@Composable
fun ClockScreen(
    state: ClockToolState,
    onUpdateState: (ClockToolState) -> Unit,
    onBack: () -> Unit
) {
    val accent = CoreKitColors.MintAccent

    var dateTime by remember { mutableStateOf(getRealDateTimeInfo()) }
    LaunchedEffect(Unit) {
        while (true) {
            dateTime = getRealDateTimeInfo()
            delay(1000L)
        }
    }

    // Состояние конструктора нового будильника
    var twelveHour by remember { mutableStateOf(com.lockrion.corekit.hub.readDeskSetting("clock12h") == "true") }
    var alarmId by remember { mutableStateOf<Int?>(null) }
    var ringing by remember { mutableStateOf(isClockRinging()) }
    LaunchedEffect(Unit) { while (true) { ringing = isClockRinging(); delay(250) } }
    var pickHour by remember { mutableStateOf(7) }
    var pickMinute by remember { mutableStateOf(30) }
    var pickDays by remember { mutableStateOf(0) }
    var pickSound by remember { mutableStateOf(true) }
    var pickVibration by remember { mutableStateOf(true) }
    val weekdays = stringResource(Res.string.alarm_weekdays).split("|")
    var pickLabel by remember { mutableStateOf("") }
    var nextAlarmId by remember { mutableStateOf((state.alarms.maxOfOrNull { it.id } ?: 100) + 1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CoreKitColors.BgCharcoal)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Верхняя панель
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                color = CoreKitColors.CardSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(Res.string.btn_back_desk),
                        color = CoreKitColors.TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Text(stringResource(Res.string.tool_clock_title), color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            // Кнопка быстрой остановки звонящего будильника
            if (ringing) Surface(
                onClick = { stopRingingAlarm(); ringing = false },
                color = Color(0xFF261418),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.6f))
            ) {
                Text(
                    text = stringResource(Res.string.alarm_stop_ringing),
                    color = Color(0xFFFF6E6E),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            } else Spacer(Modifier.width(64.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4 вкладки: Время / Будильник / Таймер / Секундомер
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CoreKitColors.CardSurface)
                .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            val tabs = listOf(
                ClockTab.TIME to stringResource(Res.string.clock_tab_time),
                ClockTab.ALARM to stringResource(Res.string.clock_tab_alarm),
                ClockTab.TIMER to stringResource(Res.string.clock_tab_timer),
                ClockTab.STOPWATCH to stringResource(Res.string.clock_tab_stopwatch),
                ClockTab.WORLD to stringResource(Res.string.clock_world)
            )
            tabs.forEach { (tab, label) ->
                val selected = state.selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) accent else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) accent.copy(alpha = 0.7f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onUpdateState(state.copy(selectedTab = tab)) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) CoreKitColors.BgCharcoal else accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (state.selectedTab) {
            ClockTab.TIME -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoreKitColors.CardSurface)
                        .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                        AnalogClockFace(dateTime.timeHHmm, dateTime.secondsSS, accent, Modifier.size(240.dp).padding(8.dp))
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (twelveHour) { val h = dateTime.timeHHmm.substringBefore(":").toIntOrNull() ?: 0; "${(h + 11) % 12 + 1}:${dateTime.timeHHmm.substringAfter(":")} ${if (h < 12) "AM" else "PM"}" } else dateTime.timeHHmm,
                                color = CoreKitColors.TextPrimary,
                                fontSize = if (twelveHour) 38.sp else 58.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = dateTime.secondsSS,
                                color = accent,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${dateTime.dayNumber} ${dateTime.monthAndWeekday}",
                            color = accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(Res.string.local_time),
                            color = CoreKitColors.TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp
                        )
                        TextButton(onClick = { twelveHour = !twelveHour; com.lockrion.corekit.hub.writeDeskSetting("clock12h", twelveHour.toString()) }) { Text(if (twelveHour) "12h" else "24h", color = accent) }
                    }
                }
            }

            ClockTab.WORLD -> {
                WorldClockPanel(dateTime.timeHHmm, accent, Modifier.fillMaxWidth().weight(1f))
            }

            ClockTab.ALARM -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.fillMaxWidth().background(CoreKitColors.CardSurface, RoundedCornerShape(14.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AlarmDialPicker(pickHour, pickMinute, accent, { pickHour = it }, { pickMinute = it })
                            Text(if (pickDays == 0) stringResource(Res.string.alarm_once) else stringResource(Res.string.alarm_repeat), color = CoreKitColors.TextSecondary)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                weekdays.forEachIndexed { index, day -> val bit = 1 shl index
                                    Text(day, color = if (pickDays and bit != 0) CoreKitColors.BgCharcoal else CoreKitColors.TextSecondary, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(if (pickDays and bit != 0) accent else CoreKitColors.CardHeaderBg).clickable { pickDays = pickDays xor bit }.padding(horizontal = 5.dp, vertical = 10.dp), fontSize = 12.sp)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(pickSound, { pickSound = it }); Text(stringResource(Res.string.alarm_sound), color = CoreKitColors.TextPrimary)
                                Checkbox(pickVibration, { pickVibration = it }); Text(stringResource(Res.string.alarm_vibration), color = CoreKitColors.TextPrimary)
                            }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActionNeonButton(stringResource(if (alarmId == null) Res.string.alarm_add_btn else Res.string.notes_save), accent, true, Modifier.weight(1f)) {
                                val id = alarmId ?: nextAlarmId++
                                val enabled = state.alarms.firstOrNull { it.id == id }?.isEnabled ?: true
                                val created = CoreAlarm(id, pickHour, pickMinute, pickLabel.trim(), enabled, pickDays, pickSound, pickVibration)
                                cancelSystemAlarm(id); if (enabled) scheduleSystemAlarm(created)
                                onUpdateState(state.copy(alarms = if (alarmId == null) listOf(created) + state.alarms else state.alarms.map { if (it.id == id) created else it }))
                                alarmId = null; pickLabel = ""
                            }
                            if (alarmId != null) TextButton(onClick = { alarmId = null; pickLabel = "" }) { Text(stringResource(Res.string.notes_cancel), color = accent) }
                        }
                    }
                    // Список будильников
                    if (state.alarms.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.alarm_empty),
                                color = CoreKitColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.alarms.forEach { alarm -> key(alarm.id) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CoreKitColors.CardSurface)
                                        .border(
                                            width = 1.dp,
                                            color = if (alarm.isEnabled) accent.copy(alpha = 0.6f) else CoreKitColors.BorderMuted,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).clickable {
                                        alarmId = alarm.id; pickHour = alarm.hour; pickMinute = alarm.minute; pickDays = alarm.days; pickLabel = alarm.label; pickSound = alarm.sound; pickVibration = alarm.vibration
                                    }) {
                                        Text(
                                            text = alarm.formattedTime(),
                                            color = if (alarm.isEnabled) CoreKitColors.TextPrimary else CoreKitColors.TextSecondary,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(if (alarm.days == 0) stringResource(Res.string.alarm_once) else weekdays.filterIndexed { index, _ -> alarm.days and (1 shl index) != 0 }.joinToString(" "), color = CoreKitColors.TextSecondary, fontSize = 11.sp)
                                        if (alarm.label.isNotBlank()) {
                                            Text(
                                                text = alarm.label,
                                                color = if (alarm.isEnabled) accent else CoreKitColors.TextSecondary,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = alarm.isEnabled,
                                            onCheckedChange = { enabled ->
                                                val updated = alarm.copy(isEnabled = enabled)
                                                if (enabled) scheduleSystemAlarm(updated) else cancelSystemAlarm(alarm.id)
                                                onUpdateState(
                                                    state.copy(
                                                        alarms = state.alarms.map { if (it.id == alarm.id) updated else it }
                                                    )
                                                )
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = accent,
                                                checkedTrackColor = accent.copy(alpha = 0.4f)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFFF6E6E),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable {
                                                    cancelSystemAlarm(alarm.id)
                                                    if (alarmId == alarm.id) { alarmId = null; pickLabel = "" }
                                                    onUpdateState(
                                                        state.copy(alarms = state.alarms.filterNot { it.id == alarm.id })
                                                    )
                                                }
                                        )
                                    }
                                }
                            } }
                        }
                    }
                }
            }

            ClockTab.TIMER -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    val sec = state.timerRemainingSec
                    val isFinished = state.timerTotalSec > 0 && sec == 0
                    if (state.isTimerRunning) {
                        DurationDial((sec % 60) / 60f, accent, Modifier.size(240.dp))
                        Text(formatTimerSeconds(sec), color = if (isFinished) Color(0xFFFF5252) else CoreKitColors.TextPrimary, fontSize = 38.sp, fontWeight = FontWeight.Black)
                    } else {
                        if (isFinished) Text(stringResource(Res.string.clock_timer_done), color = Color(0xFFFF5252))
                        TimerDialPicker(sec, accent) { duration ->
                            onUpdateState(state.copy(timerTotalSec = duration, timerRemainingSec = duration, isTimerRunning = false))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionNeonButton(
                            text = if (state.isTimerRunning) stringResource(Res.string.clock_pause) else stringResource(Res.string.clock_start),
                            accent = accent,
                            filled = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val startFrom = if (state.timerRemainingSec <= 0) state.timerTotalSec else state.timerRemainingSec
                                if (startFrom > 0) onUpdateState(state.copy(timerRemainingSec = startFrom, isTimerRunning = !state.isTimerRunning))
                            }
                        )
                        ActionNeonButton(
                            text = stringResource(Res.string.clock_reset),
                            accent = accent,
                            filled = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onUpdateState(state.copy(timerRemainingSec = state.timerTotalSec, isTimerRunning = false))
                            }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
            }

            ClockTab.STOPWATCH -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Top
                ) {
                    if (state.laps.isEmpty()) Spacer(Modifier.weight(1f))
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        DurationDial((state.stopwatchElapsedMs % 60000L) / 60000f, accent, Modifier.size(250.dp))
                        Text(
                            text = formatStopwatchMs(state.stopwatchElapsedMs),
                            color = CoreKitColors.TextPrimary,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionNeonButton(
                            text = if (state.isStopwatchRunning) stringResource(Res.string.clock_pause) else stringResource(Res.string.clock_start),
                            accent = accent,
                            filled = true,
                            modifier = Modifier.weight(1f),
                            onClick = { onUpdateState(state.copy(isStopwatchRunning = !state.isStopwatchRunning)) }
                        )
                        ActionNeonButton(
                            text = if (state.isStopwatchRunning) stringResource(Res.string.clock_lap) else stringResource(Res.string.clock_reset),
                            accent = accent,
                            filled = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (state.isStopwatchRunning) {
                                    onUpdateState(state.copy(laps = listOf(state.stopwatchElapsedMs) + state.laps))
                                } else {
                                    onUpdateState(state.copy(stopwatchElapsedMs = 0L, laps = emptyList()))
                                }
                            }
                        )
                    }
                    if (state.laps.isNotEmpty()) LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(state.laps) { idx, lapTime ->
                            val lapNumber = state.laps.size - idx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CoreKitColors.CardHeaderBg)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${stringResource(Res.string.clock_lap_prefix)} #$lapNumber",
                                    color = CoreKitColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${formatStopwatchMs(lapTime - (state.laps.getOrNull(idx + 1) ?: 0L))} / ${formatStopwatchMs(lapTime)}",
                                    color = accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (state.laps.isEmpty()) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TimeNumberField(
    value: Int,
    maxExclusive: Int,
    accent: Color,
    onChange: (Int) -> Unit
) {
    var typed by remember { mutableStateOf(value.toString().padStart(2, '0')) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(value, focused) { if (!focused) typed = value.toString().padStart(2, '0') }
    OutlinedTextField(
        value = typed,
        onValueChange = { input ->
            if (input.length <= 2 && input.all(Char::isDigit)) {
                val number = input.toIntOrNull() ?: 0
                if (number < maxExclusive) { typed = input; onChange(number) }
            }
        },
        modifier = Modifier.width(84.dp).onFocusChanged { focused = it.isFocused },
        singleLine = true,
        textStyle = TextStyle(color = CoreKitColors.TextPrimary, fontSize = 26.sp, textAlign = TextAlign.Center),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = accent, cursorColor = accent)
    )
}

@Composable
private fun ActionNeonButton(
    text: String,
    accent: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (filled) accent else accent.copy(alpha = 0.14f))
            .border(1.dp, accent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (filled) CoreKitColors.BgCharcoal else accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun AnalogClockFace(time: String, seconds: String, accent: Color, modifier: Modifier) {
    val hour = time.substringBefore(":").toIntOrNull() ?: 0
    val minute = time.substringAfter(":").toIntOrNull() ?: 0
    val second = seconds.toIntOrNull() ?: 0
    val measurer = rememberTextMeasurer()
    Canvas(modifier) {
        val r = size.minDimension * 0.47f
        fun point(turn: Float, distance: Float): Offset {
            val angle = turn * 2.0 * kotlin.math.PI - kotlin.math.PI / 2
            return center + Offset((kotlin.math.cos(angle) * distance).toFloat(), (kotlin.math.sin(angle) * distance).toFloat())
        }
        drawCircle(accent.copy(alpha = 0.35f), r, style = Stroke(1.dp.toPx()))
        for (i in 0 until 60) drawLine(accent.copy(alpha = if (i % 5 == 0) 1f else 0.35f), point(i / 60f, r * if (i % 5 == 0) 0.84f else 0.92f), point(i / 60f, r * 0.97f), if (i % 5 == 0) 2.dp.toPx() else 1.dp.toPx())
        for (i in 1..12) { val layout = measurer.measure(i.toString(), TextStyle(color = Color.White, fontSize = 13.sp)); val pos = point(i / 12f, r * .72f); drawText(layout, topLeft = pos - Offset(layout.size.width / 2f, layout.size.height / 2f)) }
        drawLine(Color.White, center, point((hour % 12 + minute / 60f) / 12f, r * 0.48f), 6.dp.toPx(), StrokeCap.Round)
        drawLine(accent, center, point((minute + second / 60f) / 60f, r * 0.72f), 4.dp.toPx(), StrokeCap.Round)
        drawLine(accent, center, point(second / 60f, r * 0.83f), 1.dp.toPx())
        drawCircle(accent, 5.dp.toPx())
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun DurationDial(turn: Float, accent: Color, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier) {
        val r = size.minDimension * .46f
        fun point(t: Float, radius: Float): Offset {
            val a = t * 2 * kotlin.math.PI - kotlin.math.PI / 2
            return center + Offset((kotlin.math.cos(a)*radius).toFloat(), (kotlin.math.sin(a)*radius).toFloat())
        }
        drawCircle(CoreKitColors.CardSurface, r)
        drawCircle(accent.copy(alpha = .5f), r, style = Stroke(1.dp.toPx()))
        for (i in 0 until 60) drawLine(accent.copy(alpha = if (i % 5 == 0) 1f else .35f), point(i/60f,r * if(i%5==0) .84f else .92f), point(i/60f,r*.97f), if(i%5==0) 2.dp.toPx() else 1.dp.toPx())
        for (i in 0 until 12) {
            val text = measurer.measure((i*5).toString().padStart(2,'0'), TextStyle(color=Color.White,fontSize=13.sp))
            drawText(text, topLeft=point(i/12f,r*.72f)-Offset(text.size.width/2f,text.size.height/2f))
        }
        drawLine(accent, center, point(turn,r*.83f), 3.dp.toPx(), StrokeCap.Round)
        drawCircle(accent, 5.dp.toPx())
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
internal fun AlarmDialPicker(hour: Int, minute: Int, accent: Color, onHour: (Int)->Unit, onMinute: (Int)->Unit) {
    var hours by remember { mutableStateOf(true) }
    var manual by remember { mutableStateOf(false) }
    val updateHour by rememberUpdatedState(onHour)
    val updateMinute by rememberUpdatedState(onMinute)
    val measurer = rememberTextMeasurer()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (manual) {
                TimeNumberField(hour,24,accent,onHour)
                Text(":",color=accent,fontSize=30.sp)
                TimeNumberField(minute,60,accent,onMinute)
            } else {
                TextButton(onClick={hours=true}) { Text(hour.toString().padStart(2,'0'), color=if(hours) accent else Color.White,fontSize=32.sp) }
                Text(":",color=accent,fontSize=30.sp)
                TextButton(onClick={hours=false}) { Text(minute.toString().padStart(2,'0'), color=if(!hours) accent else Color.White,fontSize=32.sp) }
            }
            TextButton(onClick={manual=!manual}) { Text(if(manual) "◷" else "123",color=accent) }
        }
        if (!manual) Canvas(Modifier.size(240.dp).pointerInput(hours) {
            awaitEachGesture {
                val down = awaitFirstDown()
                fun select(pos: Offset) {
                    val delta=pos-Offset(size.width/2f,size.height/2f)
                    val r=size.width*.46f
                    if(delta.getDistance()<r*.18f) return
                    val turn=(kotlin.math.atan2(delta.x.toDouble(),-delta.y.toDouble())/(2*kotlin.math.PI)+1)%1
                    if(hours) {
                        val n=(turn*12).roundToInt()%12
                        updateHour(if(delta.getDistance()<r*.65f) { if(n==0) 0 else n+12 } else if(n==0) 12 else n)
                    } else updateMinute((turn*60).roundToInt()%60)
                }
                select(down.position); down.consume()
                do {
                    val event=awaitPointerEvent()
                    val change=event.changes.firstOrNull { it.id==down.id } ?: break
                    select(change.position); change.consume()
                    if (!change.pressed) break
                } while(true)
                if(hours) hours=false
            }
        }) {
            val r=size.minDimension*.46f
            fun point(t: Float, radius: Float): Offset {
                val a=t*2*kotlin.math.PI-kotlin.math.PI/2
                return center+Offset((kotlin.math.cos(a)*radius).toFloat(),(kotlin.math.sin(a)*radius).toFloat())
            }
            drawCircle(CoreKitColors.BgCharcoal,r)
            val selected=if(hours) hour else minute
            val inner=hours && (hour==0 || hour>12)
            val tip=point(if(hours) hour%12/12f else minute/60f,r*if(inner) .48f else .83f)
            drawLine(accent,center,tip,2.dp.toPx())
            drawCircle(accent,17.dp.toPx(),tip)
            drawCircle(accent,4.dp.toPx())
            val values=if(hours) (0..23).toList() else (0 until 60 step 5).toList()
            for(v in values) {
                val pos=point(if(hours) v%12/12f else v/60f,r*if(hours&&(v==0||v>12)) .48f else .83f)
                val text=measurer.measure(v.toString().padStart(2,'0'),TextStyle(color=if(v==selected) CoreKitColors.BgCharcoal else Color.White,fontSize=14.sp))
                drawText(text,topLeft=pos-Offset(text.size.width/2f,text.size.height/2f))
            }
        }
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun TimerDialPicker(total: Int, accent: Color, onDuration: (Int)->Unit) {
    var part by remember { mutableStateOf(0) }
    val hours = part == 0
    val hour = total / 3600
    val minute = total / 60 % 60
    val second = total % 60
    val onHour: (Int) -> Unit = { onDuration(it * 3600 + minute * 60 + second) }
    val onMinute: (Int) -> Unit = { onDuration(hour * 3600 + it * 60 + second) }
    val onSecond: (Int) -> Unit = { onDuration(hour * 3600 + minute * 60 + it) }
    var manual by remember { mutableStateOf(false) }
    val updateHour by rememberUpdatedState(onHour)
    val updateMinute by rememberUpdatedState(onMinute)
    val updateSecond by rememberUpdatedState(onSecond)
    val measurer = rememberTextMeasurer()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (manual) {
                TimeNumberField(hour,100,accent,onHour)
                Text(":",color=accent,fontSize=30.sp)
                TimeNumberField(minute,60,accent,onMinute)
                Text(":",color=accent)
                TimeNumberField(second,60,accent,onSecond)
            } else {
                TextButton(onClick={part=0}) { Text(hour.toString().padStart(2,'0'), color=if(hours) accent else Color.White,fontSize=32.sp) }
                Text(":",color=accent,fontSize=30.sp)
                TextButton(onClick={part=1}) { Text(minute.toString().padStart(2,'0'), color=if(part==1) accent else Color.White,fontSize=32.sp) }
                Text(":",color=accent,fontSize=30.sp)
                TextButton(onClick={part=2}) { Text(second.toString().padStart(2,'0'),color=if(part==2) accent else Color.White,fontSize=32.sp) }
            }
        }
        Row {
            TextButton(onClick={manual=!manual}) { Text(if(manual) "◷" else "123",color=accent) }
        }
        if (!manual) Canvas(Modifier.size(240.dp).pointerInput(part) {
            awaitEachGesture {
                val down = awaitFirstDown()
                fun select(pos: Offset) {
                    val delta=pos-Offset(size.width/2f,size.height/2f)
                    val r=size.width*.46f
                    if(delta.getDistance()<r*.18f) return
                    val turn=(kotlin.math.atan2(delta.x.toDouble(),-delta.y.toDouble())/(2*kotlin.math.PI)+1)%1
                    if(hours) {
                        val n=(turn*12).roundToInt()%12
                        updateHour(if(delta.getDistance()<r*.65f) { if(n==0) 0 else n+12 } else if(n==0) 12 else n)
                    } else if(part==1) updateMinute((turn*60).roundToInt()%60) else updateSecond((turn*60).roundToInt()%60)
                }
                select(down.position); down.consume()
                do {
                    val event=awaitPointerEvent()
                    val change=event.changes.firstOrNull { it.id==down.id } ?: break
                    select(change.position); change.consume()
                    if (!change.pressed) break
                } while(true)
                if(part<2) part++
            }
        }) {
            val r=size.minDimension*.46f
            fun point(t: Float, radius: Float): Offset {
                val a=t*2*kotlin.math.PI-kotlin.math.PI/2
                return center+Offset((kotlin.math.cos(a)*radius).toFloat(),(kotlin.math.sin(a)*radius).toFloat())
            }
            drawCircle(CoreKitColors.BgCharcoal,r)
            val selected=if(hours) hour else if(part==1) minute else second
            val inner=hours && (hour==0 || hour>12)
            val tip=point(if(hours) hour%12/12f else selected/60f,r*if(inner) .48f else .83f)
            drawLine(accent,center,tip,2.dp.toPx())
            drawCircle(accent,17.dp.toPx(),tip)
            drawCircle(accent,4.dp.toPx())
            val values=if(hours) (0..23).toList() else (0 until 60 step 5).toList()
            for(v in values) {
                val pos=point(if(hours) v%12/12f else v/60f,r*if(hours&&(v==0||v>12)) .48f else .83f)
                val text=measurer.measure(v.toString().padStart(2,'0'),TextStyle(color=if(v==selected) CoreKitColors.BgCharcoal else Color.White,fontSize=14.sp))
                drawText(text,topLeft=pos-Offset(text.size.width/2f,text.size.height/2f))
            }
        }
    }
}

internal data class WorldCity(val name: String, val zone: String, val market: String = "")
internal val worldCities = listOf(
    WorldCity("London", "Europe/London", "LSE"), WorldCity("Warsaw", "Europe/Warsaw"),
    WorldCity("Minsk", "Europe/Minsk"), WorldCity("Dubai", "Asia/Dubai", "DFM"),
    WorldCity("New York", "America/New_York", "NYSE · NASDAQ"), WorldCity("Tokyo", "Asia/Tokyo", "JPX"),
    WorldCity("Sydney", "Australia/Sydney", "ASX"), WorldCity("Frankfurt", "Europe/Berlin", "XETRA"),
    WorldCity("Hong Kong", "Asia/Hong_Kong", "HKEX"), WorldCity("Shanghai", "Asia/Shanghai", "SSE"),
    WorldCity("Singapore", "Asia/Singapore", "SGX"), WorldCity("Mumbai", "Asia/Kolkata", "BSE · NSE"),
    WorldCity("Paris", "Europe/Paris", "Euronext"), WorldCity("Zurich", "Europe/Zurich", "SIX"),
    WorldCity("Toronto", "America/Toronto", "TSX"), WorldCity("Seoul", "Asia/Seoul", "KRX"),
    WorldCity("Chicago", "America/Chicago", "CME"), WorldCity("Los Angeles", "America/Los_Angeles"),
    WorldCity("São Paulo", "America/Sao_Paulo", "B3"), WorldCity("Mexico City", "America/Mexico_City"),
    WorldCity("Istanbul", "Europe/Istanbul"), WorldCity("Kyiv", "Europe/Kyiv"), WorldCity("Moscow", "Europe/Moscow"),
    WorldCity("Riyadh", "Asia/Riyadh", "Tadawul"), WorldCity("Doha", "Asia/Qatar"), WorldCity("Cairo", "Africa/Cairo"),
    WorldCity("Johannesburg", "Africa/Johannesburg", "JSE"), WorldCity("Bangkok", "Asia/Bangkok"),
    WorldCity("Jakarta", "Asia/Jakarta"), WorldCity("Auckland", "Pacific/Auckland"), WorldCity("Berlin", "Europe/Berlin"),
    WorldCity("Rome", "Europe/Rome"), WorldCity("Madrid", "Europe/Madrid"), WorldCity("Lisbon", "Europe/Lisbon"),
    WorldCity("Helsinki", "Europe/Helsinki"), WorldCity("Stockholm", "Europe/Stockholm"), WorldCity("Oslo", "Europe/Oslo"),
    WorldCity("Prague", "Europe/Prague"), WorldCity("Vienna", "Europe/Vienna"), WorldCity("Athens", "Europe/Athens"),
    WorldCity("Amsterdam", "Europe/Amsterdam", "Euronext"),
    WorldCity("Brussels", "Europe/Brussels"),
    WorldCity("Copenhagen", "Europe/Copenhagen"),
    WorldCity("Dublin", "Europe/Dublin"),
    WorldCity("Edinburgh", "Europe/London"),
    WorldCity("Manchester", "Europe/London"),
    WorldCity("Barcelona", "Europe/Madrid"),
    WorldCity("Milan", "Europe/Rome", "Borsa Italiana"),
    WorldCity("Munich", "Europe/Berlin"),
    WorldCity("Hamburg", "Europe/Berlin"),
    WorldCity("Geneva", "Europe/Zurich"),
    WorldCity("Budapest", "Europe/Budapest"),
    WorldCity("Bucharest", "Europe/Bucharest"),
    WorldCity("Sofia", "Europe/Sofia"),
    WorldCity("Belgrade", "Europe/Belgrade"),
    WorldCity("Zagreb", "Europe/Zagreb"),
    WorldCity("Ljubljana", "Europe/Ljubljana"),
    WorldCity("Bratislava", "Europe/Bratislava"),
    WorldCity("Vilnius", "Europe/Vilnius"),
    WorldCity("Riga", "Europe/Riga"),
    WorldCity("Tallinn", "Europe/Tallinn"),
    WorldCity("Reykjavik", "Atlantic/Reykjavik"),
    WorldCity("Tbilisi", "Asia/Tbilisi"),
    WorldCity("Yerevan", "Asia/Yerevan"),
    WorldCity("Baku", "Asia/Baku"),
    WorldCity("Almaty", "Asia/Almaty"),
    WorldCity("Tashkent", "Asia/Tashkent"),
    WorldCity("Karachi", "Asia/Karachi"),
    WorldCity("Delhi", "Asia/Kolkata"),
    WorldCity("Dhaka", "Asia/Dhaka"),
    WorldCity("Kathmandu", "Asia/Kathmandu"),
    WorldCity("Colombo", "Asia/Colombo"),
    WorldCity("Kuala Lumpur", "Asia/Kuala_Lumpur"),
    WorldCity("Manila", "Asia/Manila"),
    WorldCity("Hanoi", "Asia/Ho_Chi_Minh"),
    WorldCity("Taipei", "Asia/Taipei", "TWSE"),
    WorldCity("Beijing", "Asia/Shanghai"),
    WorldCity("Shenzhen", "Asia/Shanghai", "SZSE"),
    WorldCity("Osaka", "Asia/Tokyo"),
    WorldCity("Abu Dhabi", "Asia/Dubai", "ADX"),
    WorldCity("Muscat", "Asia/Muscat"),
    WorldCity("Kuwait City", "Asia/Kuwait"),
    WorldCity("Manama", "Asia/Bahrain"),
    WorldCity("Amman", "Asia/Amman"),
    WorldCity("Jerusalem", "Asia/Jerusalem"),
    WorldCity("Nairobi", "Africa/Nairobi"),
    WorldCity("Lagos", "Africa/Lagos"),
    WorldCity("Casablanca", "Africa/Casablanca"),
    WorldCity("Cape Town", "Africa/Johannesburg"),
    WorldCity("Boston", "America/New_York"),
    WorldCity("Miami", "America/New_York"),
    WorldCity("Washington", "America/New_York"),
    WorldCity("San Francisco", "America/Los_Angeles"),
    WorldCity("Seattle", "America/Los_Angeles"),
    WorldCity("Denver", "America/Denver"),
    WorldCity("Vancouver", "America/Vancouver"),
    WorldCity("Montreal", "America/Toronto"),
    WorldCity("Buenos Aires", "America/Argentina/Buenos_Aires"),
    WorldCity("Santiago", "America/Santiago"),
    WorldCity("Lima", "America/Lima"),
    WorldCity("Dallas", "America/Chicago"),
    WorldCity("Houston", "America/Chicago"),
    WorldCity("Austin", "America/Chicago"),
    WorldCity("San Antonio", "America/Chicago"),
    WorldCity("Minneapolis", "America/Chicago"),
    WorldCity("New Orleans", "America/Chicago"),
    WorldCity("St. Louis", "America/Chicago"),
    WorldCity("Kansas City", "America/Chicago"),
    WorldCity("Oklahoma City", "America/Chicago"),
    WorldCity("Omaha", "America/Chicago"),
    WorldCity("Memphis", "America/Chicago"),
    WorldCity("Nashville", "America/Chicago"),
    WorldCity("Milwaukee", "America/Chicago"),
    WorldCity("Des Moines", "America/Chicago"),
    WorldCity("Tulsa", "America/Chicago"),
    WorldCity("Little Rock", "America/Chicago"),
    WorldCity("Birmingham", "America/Chicago"),
    WorldCity("Baton Rouge", "America/Chicago"),
    WorldCity("Corpus Christi", "America/Chicago"),
    WorldCity("Fort Worth", "America/Chicago"),
    WorldCity("Atlanta", "America/New_York"),
    WorldCity("Philadelphia", "America/New_York"),
    WorldCity("Charlotte", "America/New_York"),
    WorldCity("Orlando", "America/New_York"),
    WorldCity("Tampa", "America/New_York"),
    WorldCity("Jacksonville", "America/New_York"),
    WorldCity("Raleigh", "America/New_York"),
    WorldCity("Richmond", "America/New_York"),
    WorldCity("Baltimore", "America/New_York"),
    WorldCity("Pittsburgh", "America/New_York"),
    WorldCity("Cleveland", "America/New_York"),
    WorldCity("Columbus", "America/New_York"),
    WorldCity("Cincinnati", "America/New_York"),
    WorldCity("Buffalo", "America/New_York"),
    WorldCity("Providence", "America/New_York"),
    WorldCity("Charleston", "America/New_York"),
    WorldCity("Savannah", "America/New_York"),
    WorldCity("Fort Lauderdale", "America/New_York"),
    WorldCity("Detroit", "America/Detroit"),
    WorldCity("Indianapolis", "America/Indiana/Indianapolis"),
    WorldCity("San Diego", "America/Los_Angeles"),
    WorldCity("Las Vegas", "America/Los_Angeles"),
    WorldCity("Portland", "America/Los_Angeles"),
    WorldCity("Sacramento", "America/Los_Angeles"),
    WorldCity("San Jose", "America/Los_Angeles"),
    WorldCity("Fresno", "America/Los_Angeles"),
    WorldCity("Oakland", "America/Los_Angeles"),
    WorldCity("Long Beach", "America/Los_Angeles"),
    WorldCity("Spokane", "America/Los_Angeles"),
    WorldCity("Reno", "America/Los_Angeles"),
    WorldCity("Phoenix", "America/Phoenix"),
    WorldCity("Tucson", "America/Phoenix"),
    WorldCity("Salt Lake City", "America/Denver"),
    WorldCity("Albuquerque", "America/Denver"),
    WorldCity("Colorado Springs", "America/Denver"),
    WorldCity("Boise", "America/Denver"),
    WorldCity("El Paso", "America/Denver"),
    WorldCity("Honolulu", "Pacific/Honolulu"),
    WorldCity("Anchorage", "America/Anchorage"),
    WorldCity("Fairbanks", "America/Anchorage"),
    WorldCity("Calgary", "America/Edmonton"),
    WorldCity("Edmonton", "America/Edmonton"),
    WorldCity("Winnipeg", "America/Winnipeg"),
    WorldCity("Halifax", "America/Halifax"),
    WorldCity("St. John's", "America/St_Johns"),
    WorldCity("Ottawa", "America/Toronto"),
    WorldCity("Quebec City", "America/Toronto"),
    WorldCity("Bogota", "America/Bogota"),
    WorldCity("Caracas", "America/Caracas"),
    WorldCity("Quito", "America/Guayaquil"),
    WorldCity("Guayaquil", "America/Guayaquil"),
    WorldCity("La Paz", "America/La_Paz"),
    WorldCity("Montevideo", "America/Montevideo"),
    WorldCity("Rio de Janeiro", "America/Sao_Paulo"),
    WorldCity("Brasilia", "America/Sao_Paulo"),
    WorldCity("Asuncion", "America/Asuncion"),
    WorldCity("Panama City", "America/Panama"),
    WorldCity("San Jose (Costa Rica)", "America/Costa_Rica"),
    WorldCity("Guatemala City", "America/Guatemala"),
    WorldCity("Havana", "America/Havana"),
    WorldCity("Kingston", "America/Jamaica"),
    WorldCity("San Juan", "America/Puerto_Rico"),
    WorldCity("Santo Domingo", "America/Santo_Domingo"),
    WorldCity("Lyon", "Europe/Paris"),
    WorldCity("Marseille", "Europe/Paris"),
    WorldCity("Nice", "Europe/Paris"),
    WorldCity("Naples", "Europe/Rome"),
    WorldCity("Florence", "Europe/Rome"),
    WorldCity("Valencia", "Europe/Madrid"),
    WorldCity("Seville", "Europe/Madrid"),
    WorldCity("Krakow", "Europe/Warsaw"),
    WorldCity("Gdansk", "Europe/Warsaw"),
    WorldCity("Wroclaw", "Europe/Warsaw"),
    WorldCity("Poznan", "Europe/Warsaw"),
    WorldCity("Liverpool", "Europe/London"),
    WorldCity("Birmingham (UK)", "Europe/London"),
    WorldCity("Glasgow", "Europe/London"),
    WorldCity("Bristol", "Europe/London"),
    WorldCity("Cologne", "Europe/Berlin"),
    WorldCity("Dusseldorf", "Europe/Berlin"),
    WorldCity("Stuttgart", "Europe/Berlin"),
    WorldCity("Rotterdam", "Europe/Amsterdam"),
    WorldCity("Basel", "Europe/Zurich"),
    WorldCity("Lviv", "Europe/Kyiv"),
    WorldCity("Odesa", "Europe/Kyiv"),
    WorldCity("Kyoto", "Asia/Tokyo"),
    WorldCity("Nagoya", "Asia/Tokyo"),
    WorldCity("Sapporo", "Asia/Tokyo"),
    WorldCity("Guangzhou", "Asia/Shanghai"),
    WorldCity("Chengdu", "Asia/Shanghai"),
    WorldCity("Chongqing", "Asia/Shanghai"),
    WorldCity("Hangzhou", "Asia/Shanghai"),
    WorldCity("Nanjing", "Asia/Shanghai"),
    WorldCity("Wuhan", "Asia/Shanghai"),
    WorldCity("Bengaluru", "Asia/Kolkata"),
    WorldCity("Chennai", "Asia/Kolkata"),
    WorldCity("Hyderabad", "Asia/Kolkata"),
    WorldCity("Kolkata", "Asia/Kolkata"),
    WorldCity("Pune", "Asia/Kolkata"),
    WorldCity("Ho Chi Minh City", "Asia/Ho_Chi_Minh"),
    WorldCity("Perth", "Australia/Perth"),
    WorldCity("Melbourne", "Australia/Melbourne"),
    WorldCity("Brisbane", "Australia/Brisbane"),
    WorldCity("Adelaide", "Australia/Adelaide"),
    WorldCity("Darwin", "Australia/Darwin"),
    WorldCity("Wellington", "Pacific/Auckland"),
    WorldCity("Accra", "Africa/Accra"),
    WorldCity("Addis Ababa", "Africa/Addis_Ababa"),
    WorldCity("Dakar", "Africa/Dakar"),
    WorldCity("Tunis", "Africa/Tunis"),
    WorldCity("Algiers", "Africa/Algiers"),
    WorldCity("Jeddah", "Asia/Riyadh"),
    WorldCity("Baghdad", "Asia/Baghdad"),
    WorldCity("Tehran", "Asia/Tehran"),
    WorldCity("Kabul", "Asia/Kabul"),
    WorldCity("Busan", "Asia/Seoul")
)

@Composable
private fun WorldClockPanel(tick: String, accent: Color, modifier: Modifier) {
    var selected by remember { mutableStateOf(com.lockrion.corekit.hub.readDeskSetting("clockCities")?.split("|")?.filter { name -> worldCities.any { it.name == name } } ?: listOf("Dallas") + worldCities.take(9).map { it.name }) }
    LaunchedEffect(Unit) {
        if (com.lockrion.corekit.hub.readDeskSetting("clockDallasAdded028") != "true") {
            if ("Dallas" !in selected) selected = listOf("Dallas") + selected
            com.lockrion.corekit.hub.writeDeskSetting("clockCities", selected.joinToString("|"))
            com.lockrion.corekit.hub.writeDeskSetting("clockDallasAdded028", "true")
        }
    }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    fun save(names: List<String>) { selected = names; com.lockrion.corekit.hub.writeDeskSetting("clockCities", names.joinToString("|")) }
    Column(modifier.fillMaxWidth().fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (adding) {
            TextButton(onClick = { adding = false; query = "" }) { Text(stringResource(Res.string.notes_cancel), color = accent) }
            OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(Res.string.clock_city_search)) })
            val available = worldCities.filter { it.name !in selected && it.name.contains(query.trim(), ignoreCase = true) }.sortedBy { it.name }
            if (available.isEmpty()) Text(stringResource(Res.string.clock_city_empty), color = CoreKitColors.TextSecondary)
            LazyColumn(Modifier.weight(1f)) {
                items(available, key = { it.name }) { city ->
                    Row(Modifier.fillMaxWidth().clickable { save(selected + city.name); query = "" }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(city.name, modifier = Modifier.weight(1f), color = CoreKitColors.TextPrimary)
                        Text("+", color = accent, fontSize = 24.sp)
                    }
                    Divider(color = CoreKitColors.BorderMuted)
                }
            }
        } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { editing = !editing }) { Text(stringResource(if (editing) Res.string.notes_save else Res.string.clock_city_edit), color = accent) }
            TextButton(onClick = { query = ""; adding = true }) { Text(stringResource(Res.string.clock_city_add), color = accent) }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(selected, key = { _, name -> name }) { index, name ->
                val city = worldCities.first { it.name == name }
                Row(Modifier.fillMaxWidth().height(56.dp).background(CoreKitColors.CardSurface, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(city.name, modifier = Modifier.weight(1f), color = if (city.market.isNotEmpty()) Color(0xFFE9C46A) else CoreKitColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(remember(tick, city.zone) { worldClockTime(city.zone) }, color = accent, fontWeight = FontWeight.Bold)
                    if (editing) {
                        TextButton(onClick = { if (index > 0) save(selected.toMutableList().apply { add(index - 1, removeAt(index)) }) }, enabled = index > 0) { Text("↑") }
                        IconButton(onClick = { save(selected.filterNot { it == name }) }) { Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFFF6E6E)) }
                    }
                }
            }
        }
    }
    }
}
