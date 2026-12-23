package com.lockrion.corekit.tools.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.*
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterialApi::class, ExperimentalResourceApi::class)
@Composable
fun CalendarScreen(
    events: List<CalendarEvent>,
    onAddEvent: (CalendarEvent) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onBack: () -> Unit,
    russian: Boolean = false
) {
    val accent = CoreKitColors.AmberAccent
    var monthOffset by remember { mutableStateOf(0) }
    val gridInfo = remember(monthOffset) { getMonthGridInfo(0, monthOffset) }

    var selectedDateKey by remember { mutableStateOf(gridInfo.todayKey) }
    var newEventTitle by remember { mutableStateOf("") }
    var newEventTime by remember { mutableStateOf("12:00") }
    var nextEventId by remember { mutableStateOf((events.maxOfOrNull { it.id } ?: 0L) + 1L) }

    val weekdays = stringResource(Res.string.cal_weekdays).split(",")
    var showUpcoming by remember { mutableStateOf(false) }
    var details by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }
    var allDay by remember { mutableStateOf(false) }
    var recurrence by remember { mutableStateOf(0) }
    var colorIndex by remember { mutableStateOf(0) }
    val palette = listOf(accent, Color(0xFF64B5F6), Color(0xFF81C784), Color(0xFFF06292))
    val repeatLabels = if (russian) listOf("Нет", "День", "Неделя", "Месяц", "Год") else listOf("None", "Daily", "Weekly", "Monthly", "Yearly")
    val now = calendarNow()
    val selectedDayEvents = if (showUpcoming) upcomingCalendarEvents(events, now.take(10), now.takeLast(5)) else events.filter { it.occursOn(selectedDateKey) }.sortedBy { it.time }

    val fieldColors = TextFieldDefaults.outlinedTextFieldColors(
        textColor = CoreKitColors.TextPrimary,
        cursorColor = accent,
        focusedBorderColor = accent,
        unfocusedBorderColor = CoreKitColors.BorderMuted,
        backgroundColor = CoreKitColors.CardSurface
    )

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

            Text(
                text = stringResource(Res.string.tool_calendar_title),
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Переключатель месяца
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CoreKitColors.CardSurface)
                .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { monthOffset-- }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Prev", tint = accent)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = gridInfo.monthTitle,
                    color = CoreKitColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                if (monthOffset != 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.cal_today),
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .clickable {
                                monthOffset = 0
                                selectedDateKey = getMonthGridInfo(0, 0).todayKey
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            IconButton(onClick = { monthOffset++ }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next", tint = accent)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Сетка месяца
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CoreKitColors.CardSurface)
                .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { idx, dayName ->
                    Text(
                        text = dayName,
                        color = if (idx >= 5) accent.copy(alpha = 0.8f) else CoreKitColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val totalCells = gridInfo.firstDayOffset + gridInfo.daysInMonth
            val rowsCount = (totalCells + 6) / 7

            for (row in 0 until rowsCount) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - gridInfo.firstDayOffset + 1
                        if (dayNum in 1..gridInfo.daysInMonth) {
                            val mStr = if (gridInfo.month < 10) "0${gridInfo.month}" else "${gridInfo.month}"
                            val dStr = if (dayNum < 10) "0$dayNum" else "$dayNum"
                            val dateKey = "${gridInfo.year}-$mStr-$dStr"

                            val isSelected = dateKey == selectedDateKey
                            val isToday = dateKey == gridInfo.todayKey
                            val hasEvents = events.any { it.occursOn(dateKey) }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            isSelected -> accent
                                            isToday -> accent.copy(alpha = 0.16f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(
                                        width = if (isToday && !isSelected) 1.dp else 0.dp,
                                        color = if (isToday && !isSelected) accent else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedDateKey = dateKey },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = if (isSelected) CoreKitColors.BgCharcoal else CoreKitColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                    if (hasEvents) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) CoreKitColors.BgCharcoal else accent)
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(36.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Быстрое добавление события на выбранную дату
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newEventTime,
                onValueChange = { if (it.length <= 5) newEventTime = it },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                modifier = Modifier.width(74.dp)
            )
            OutlinedTextField(
                value = newEventTitle,
                onValueChange = { newEventTitle = it },
                placeholder = { Text(stringResource(Res.string.cal_event_hint), color = CoreKitColors.TextSecondary, fontSize = 12.sp) },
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
                        if (newEventTitle.isNotBlank() && (allDay || (validEventTime(newEventTime) && (endTime.isBlank() || (validEventTime(endTime) && endTime >= newEventTime))))) {
                            onAddEvent(
                                CalendarEvent(
                                    id = nextEventId++,
                                    dateKey = selectedDateKey,
                                    time = if (allDay) "00:00" else newEventTime,
                                    title = newEventTitle.trim(), description = description, endTime = if (allDay) "" else endTime, allDay = allDay, repeat = recurrence, color = colorIndex
                                )
                            )
                            newEventTitle = ""
                            description = ""; endTime = ""; allDay = false; recurrence = 0; colorIndex = 0
                        }
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.cal_add_btn),
                    color = CoreKitColors.BgCharcoal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { details = true }) { Text(if (russian) "Параметры события" else "Event options", color = accent) }
            TextButton(onClick = { showUpcoming = !showUpcoming }) { Text(if (showUpcoming) (if (russian) "День" else "Day") else (if (russian) "Предстоящие" else "Upcoming"), color = accent) }
        }
        if (details) AlertDialog(onDismissRequest = { details = false }, title = { Text(if (russian) "Параметры события" else "Event options") }, text = {
            Column {
                OutlinedTextField(description, { description = it }, label = { Text(if (russian) "Описание" else "Description") })
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(allDay, { allDay = it }); Text(if (russian) "Весь день" else "All day") }
                if (!allDay) OutlinedTextField(endTime, { if (it.length <= 5) endTime = it }, label = { Text(if (russian) "Конец HH:mm" else "End HH:mm") })
                Text(if (russian) "Повтор" else "Repeat")
                repeatLabels.forEachIndexed { i, label -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(recurrence == i, { recurrence = i }); Text(label) } }
                Row { palette.forEachIndexed { i, c -> Box(Modifier.padding(4.dp).size(28.dp).background(c, CircleShape).border(if (colorIndex == i) 3.dp else 0.dp, Color.White, CircleShape).clickable { colorIndex = i }) } }
            }
        }, confirmButton = { TextButton(onClick = { details = false }) { Text("OK") } })

        // Список событий выбранного дня
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(CoreKitColors.CardSurface)
                .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            Text(
                text = if (showUpcoming) (if (russian) "Предстоящие" else "Upcoming") else selectedDateKey,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (selectedDayEvents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(Res.string.cal_no_events_day),
                        color = CoreKitColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(selectedDayEvents, key = { it.id }) { ev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CoreKitColors.CardHeaderBg)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = (if (showUpcoming) ev.dateKey + " " else "") + (if (ev.allDay) (if (russian) "Весь день" else "All day") else ev.time + if (ev.endTime.isNotBlank()) "–${ev.endTime}" else ""),
                                    color = palette.getOrElse(ev.color) { accent },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = ev.title + if (ev.description.isNotBlank()) " · ${ev.description}" else "",
                                    color = CoreKitColors.TextPrimary,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFFF6E6E),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onDeleteEvent(ev.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
