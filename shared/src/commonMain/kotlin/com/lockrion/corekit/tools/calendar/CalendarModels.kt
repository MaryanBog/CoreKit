package com.lockrion.corekit.tools.calendar

data class CalendarEvent(
    val id: Long,
    val dateKey: String, // YYYY-MM-DD
    val time: String,    // HH:mm
    val title: String,
    val description: String = "",
    val endTime: String = "",
    val allDay: Boolean = false,
    val repeat: Int = 0,
    val color: Int = 0
)

data class MonthGridInfo(
    val year: Int,
    val month: Int, // 1..12
    val monthTitle: String,
    val daysInMonth: Int,
    val firstDayOffset: Int, // 0 = Пн .. 6 = Вс
    val todayKey: String
)

expect fun getMonthGridInfo(yearOffset: Int, monthOffset: Int): MonthGridInfo

internal fun createCalendarEvent(events: List<CalendarEvent>, date: String, time: String, title: String, allDay: Boolean): CalendarEvent =
    CalendarEvent((events.maxOfOrNull { it.id } ?: 0L) + 1L, date, if (allDay) "00:00" else time, title.trim(), allDay = allDay)
internal fun editCalendarEvent(original: CalendarEvent, time: String, title: String, allDay: Boolean): CalendarEvent =
    original.copy(title = title.trim(), time = if (allDay) "00:00" else time, allDay = allDay)
internal fun updateCalendarEvent(events: List<CalendarEvent>, event: CalendarEvent) = events.map { if (it.id == event.id) event else it }
internal fun removeCalendarEvent(events: List<CalendarEvent>, id: Long) = events.filterNot { it.id == id }
internal fun calendarEventsOn(events: List<CalendarEvent>, date: String) = events.filter { it.occursOn(date) }.sortedBy { it.time }
