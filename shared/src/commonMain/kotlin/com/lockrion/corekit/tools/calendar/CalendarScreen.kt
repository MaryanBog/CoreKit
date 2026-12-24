package com.lockrion.corekit.tools.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.lockrion.corekit.tools.clock.AlarmDialPicker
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
    onUpdateEvent: (CalendarEvent) -> Unit,
    onBack: () -> Unit,
    russian: Boolean = false
) {
    val accent = CoreKitColors.AmberAccent
    var monthOffset by remember { mutableStateOf(0) }
    val gridInfo = remember(monthOffset) { getMonthGridInfo(0, monthOffset) }

    var selectedDateKey by remember { mutableStateOf(gridInfo.todayKey) }
    var editing by remember { mutableStateOf<CalendarEvent?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    val weekdays = stringResource(Res.string.cal_weekdays).split(",")
    val palette = listOf(accent, Color(0xFF64B5F6), Color(0xFF81C784), Color(0xFFF06292))
    val selectedDayEvents = calendarEventsOn(events, selectedDateKey)
    fun changeMonth(delta: Int) {
        monthOffset += delta
        val month = getMonthGridInfo(0, monthOffset)
        selectedDateKey = if (monthOffset == 0) month.todayKey else "${month.year}-${month.month.toString().padStart(2, '0')}-01"
    }
    val months = if (russian) listOf("января", "февраля", "марта", "апреля", "мая", "июня", "июля", "августа", "сентября", "октября", "ноября", "декабря") else listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    val dateParts = selectedDateKey.split("-")
    val dateLabel = "${dateParts[2].toInt()} ${months[dateParts[1].toInt()-1]} ${dateParts[0]}"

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
        Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
            Surface(
                modifier = Modifier.align(Alignment.CenterStart),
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
                modifier = Modifier.align(Alignment.Center),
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
            IconButton(onClick = { changeMonth(-1) }, modifier = Modifier.size(34.dp)) {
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

            }

            IconButton(onClick = { changeMonth(1) }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next", tint = accent)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Сетка месяца
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(monthOffset) {
                    var drag = 0f
                    detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragEnd = { if (drag > 70.dp.toPx()) changeMonth(-1) else if (drag < -70.dp.toPx()) changeMonth(1) }) { change, amount -> change.consume(); drag += amount }
                }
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
                                    .height(44.dp)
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
                                        color = if (isSelected) CoreKitColors.BgCharcoal else if (col >= 5) accent else CoreKitColors.TextPrimary,
                                        fontSize = 14.sp,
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
                            Spacer(modifier = Modifier.weight(1f).height(44.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(dateLabel, color = accent, fontWeight = FontWeight.Bold)
            TextButton(onClick = { monthOffset = 0; selectedDateKey = getMonthGridInfo(0, 0).todayKey }) { Text(stringResource(Res.string.cal_today), color = accent) }
        }
        Button(onClick = { editing = null; showEditor = true }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(backgroundColor = accent, contentColor = CoreKitColors.BgCharcoal), shape = RoundedCornerShape(10.dp)) {
            Text(if (russian) "+ Добавить событие" else "+ Add event")
        }
        Spacer(Modifier.height(10.dp))
        if (selectedDayEvents.isEmpty()) {
            Text(stringResource(Res.string.cal_no_events_day), color = CoreKitColors.TextSecondary, modifier = Modifier.fillMaxWidth().padding(20.dp), textAlign = TextAlign.Center)
        } else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(selectedDayEvents, key = { it.id }) { ev ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CoreKitColors.CardSurface).clickable { editing = ev; showEditor = true }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (ev.allDay) (if (russian) "Весь день" else "All day") else ev.time, color = palette.getOrElse(ev.color) { accent }, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Text(ev.title, Modifier.weight(1f), color = CoreKitColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Default.KeyboardArrowRight, null, tint = accent)
                }
            }
        }
    }
    if (showEditor) {
        val original = editing
        var title by remember(original) { mutableStateOf(original?.title ?: "") }
        var hour by remember(original) { mutableStateOf(original?.time?.take(2)?.toIntOrNull() ?: 12) }
        var minute by remember(original) { mutableStateOf(original?.time?.takeLast(2)?.toIntOrNull() ?: 0) }
        var allDay by remember(original) { mutableStateOf(original?.allDay ?: false) }
        var pickTime by remember { mutableStateOf(false) }
        var confirmDelete by remember { mutableStateOf(false) }
        val time = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
        AlertDialog(onDismissRequest = { showEditor = false }, backgroundColor = CoreKitColors.CardSurface,
            title = { Text(dateLabel, color = accent) },
            text = {
                Column {
                    OutlinedTextField(title, { title = it }, label = { Text(stringResource(Res.string.cal_event_hint)) }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    if (!allDay) TextButton(onClick = { pickTime = !pickTime }, modifier = Modifier.fillMaxWidth()) { Text(time, color = accent, fontSize = 24.sp) }
                    if (!allDay && pickTime) AlarmDialPicker(hour, minute, accent, { hour = it }, { minute = it })
                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(allDay, { allDay = it }, colors = CheckboxDefaults.colors(checkedColor = accent)); Text(if (russian) "Весь день" else "All day", color = CoreKitColors.TextPrimary) }
                    if (original != null) TextButton(onClick = { confirmDelete = true }) { Text(if (russian) "Удалить" else "Delete", color = Color(0xFFFF6E6E)) }
                }
            }, confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    if (original == null) onAddEvent(createCalendarEvent(events, selectedDateKey, time, title, allDay))
                    else onUpdateEvent(editCalendarEvent(original, time, title, allDay))
                    showEditor = false
                }) { Text(if (russian) "Сохранить" else "Save", color = if (title.isNotBlank()) accent else CoreKitColors.TextSecondary) }
            }, dismissButton = { TextButton(onClick = { showEditor = false }) { Text(if (russian) "Отмена" else "Cancel", color = accent) } })
        if (confirmDelete && original != null) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text(if (russian) "Удалить событие?" else "Delete event?") }, confirmButton = { TextButton(onClick = { onDeleteEvent(original.id); showEditor = false }) { Text(if (russian) "Удалить" else "Delete") } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(if (russian) "Отмена" else "Cancel") } })
    }
}
