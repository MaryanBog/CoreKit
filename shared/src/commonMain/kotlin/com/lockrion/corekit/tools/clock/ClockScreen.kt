package com.lockrion.corekit.tools.clock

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
    var customSeconds by remember { mutableStateOf("") }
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

            // Кнопка быстрой остановки звонящего будильника
            Surface(
                onClick = { stopRingingAlarm() },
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
            }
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
                        .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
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
                        color = if (selected) accent else CoreKitColors.TextSecondary,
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
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoreKitColors.CardSurface)
                        .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("London" to "Europe/London", "Warsaw" to "Europe/Warsaw", "Minsk" to "Europe/Minsk", "Dubai" to "Asia/Dubai", "New York" to "America/New_York", "Tokyo" to "Asia/Tokyo", "Sydney" to "Australia/Sydney")) { (city, zone) ->
                        Row(Modifier.fillMaxWidth().background(CoreKitColors.CardSurface, RoundedCornerShape(12.dp)).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(city, color = CoreKitColors.TextPrimary)
                            Text(remember(dateTime, zone) { worldClockTime(zone) }, color = accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            ClockTab.ALARM -> {
                val fieldColors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = CoreKitColors.TextPrimary,
                    cursorColor = accent,
                    focusedBorderColor = accent,
                    unfocusedBorderColor = CoreKitColors.BorderMuted,
                    backgroundColor = CoreKitColors.CardHeaderBg
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Блок настройки нового будильника
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CoreKitColors.CardSurface)
                            .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Часы
                            TimeWheelStepper(
                                value = pickHour,
                                maxExclusive = 24,
                                accent = accent,
                                onChange = { pickHour = it }
                            )
                            Text(
                                text = ":",
                                color = accent,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black
                            )
                            // Минуты
                            TimeWheelStepper(
                                value = pickMinute,
                                maxExclusive = 60,
                                accent = accent,
                                onChange = { pickMinute = it }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = pickLabel,
                                onValueChange = { pickLabel = it },
                                placeholder = {
                                    Text(stringResource(Res.string.alarm_label_hint), color = CoreKitColors.TextSecondary, fontSize = 12.sp)
                                },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                textStyle = TextStyle(fontSize = 13.sp),
                                modifier = Modifier.weight(1f)
                            )

                            Box(
                                modifier = Modifier
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent)
                                    .clickable {
                                        val created = CoreAlarm(
                                            id = nextAlarmId++,
                                            hour = pickHour,
                                            minute = pickMinute,
                                            label = pickLabel.trim(),
                                            isEnabled = true, days = pickDays, sound = pickSound, vibration = pickVibration
                                        )
                                        scheduleSystemAlarm(created)
                                        onUpdateState(state.copy(alarms = listOf(created) + state.alarms))
                                        pickLabel = ""
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(Res.string.alarm_add_btn),
                                    color = CoreKitColors.BgCharcoal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        weekdays.forEachIndexed { index, day ->
                            val bit = 1 shl index
                            Text(day, color = if (pickDays and bit != 0) accent else CoreKitColors.TextSecondary,
                                modifier = Modifier.clickable { pickDays = pickDays xor bit }.padding(5.dp), fontSize = 12.sp)
                        }
                    }
                    Text(if (pickDays == 0) stringResource(Res.string.alarm_once) else stringResource(Res.string.alarm_repeat), color = CoreKitColors.TextSecondary, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(pickSound, { pickSound = it })
                        Text(stringResource(Res.string.alarm_sound), color = CoreKitColors.TextPrimary)
                        Checkbox(pickVibration, { pickVibration = it })
                        Text(stringResource(Res.string.alarm_vibration), color = CoreKitColors.TextPrimary)
                    }
                    // Список будильников
                    if (state.alarms.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.alarm_empty),
                                color = CoreKitColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.alarms, key = { it.id }) { alarm ->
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
                                    Column(modifier = Modifier.weight(1f)) {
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
                                                    onUpdateState(
                                                        state.copy(alarms = state.alarms.filterNot { it.id == alarm.id })
                                                    )
                                                }
                                        )
                                    }
                                }
                            }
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
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CoreKitColors.CardHeaderBg)
                            .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val isFinished = state.timerTotalSec > 0 && state.timerRemainingSec == 0
                            Text(
                                text = formatTimerSeconds(state.timerRemainingSec),
                                color = if (isFinished) Color(0xFFFF5252) else CoreKitColors.TextPrimary,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            )
                            if (isFinished) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(Res.string.clock_timer_done),
                                    color = Color(0xFFFF5252),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(60 to "1m", 300 to "5m", 900 to "15m", 1500 to "25m")
                        presets.forEach { (sec, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CoreKitColors.CardSurface)
                                    .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateState(
                                            state.copy(
                                                timerTotalSec = sec,
                                                timerRemainingSec = sec,
                                                isTimerRunning = false
                                            )
                                        )
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = label, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = customSeconds, onValueChange = { customSeconds = it.filter(Char::isDigit).take(6) }, label = { Text(stringResource(Res.string.clock_custom_seconds)) }, singleLine = true, modifier = Modifier.weight(1f))
                        TextButton(onClick = { customSeconds.toIntOrNull()?.takeIf { it in 1..359999 }?.let { onUpdateState(state.copy(timerTotalSec = it, timerRemainingSec = it, isTimerRunning = false)) } }, enabled = !state.isTimerRunning) { Text("OK") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(-60 to "-1m", 60 to "+1m").forEach { (delta, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CoreKitColors.CardSurface)
                                    .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(10.dp))
                                    .clickable {
                                        val next = (state.timerRemainingSec + delta).coerceIn(1, 359999)
                                        onUpdateState(
                                            state.copy(
                                                timerTotalSec = next,
                                                timerRemainingSec = next,
                                                isTimerRunning = false
                                            )
                                        )
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = label, color = CoreKitColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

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
                                onUpdateState(state.copy(timerRemainingSec = startFrom, isTimerRunning = !state.isTimerRunning))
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
                }
            }

            ClockTab.STOPWATCH -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CoreKitColors.CardHeaderBg)
                            .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatStopwatchMs(state.stopwatchElapsedMs),
                            color = CoreKitColors.TextPrimary,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CoreKitColors.CardSurface)
                            .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(14.dp))
                            .padding(10.dp),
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
                                    text = formatStopwatchMs(lapTime),
                                    color = accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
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
                }
            }
        }
    }
}

@Composable
private fun TimeWheelStepper(
    value: Int,
    maxExclusive: Int,
    accent: Color,
    onChange: (Int) -> Unit
) {
    val formatted = if (value < 10) "0$value" else "$value"
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(68.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CoreKitColors.CardHeaderBg)
                .clickable { onChange((value + 1) % maxExclusive) },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "+", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = formatted,
            color = CoreKitColors.TextPrimary,
            fontSize = 38.sp,
            fontWeight = FontWeight.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(68.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CoreKitColors.CardHeaderBg)
                .clickable { onChange((value - 1 + maxExclusive) % maxExclusive) },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "−", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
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
