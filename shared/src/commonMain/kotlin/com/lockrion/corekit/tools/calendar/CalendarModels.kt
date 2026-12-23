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
