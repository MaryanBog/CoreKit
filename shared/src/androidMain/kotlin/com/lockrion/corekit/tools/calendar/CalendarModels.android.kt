package com.lockrion.corekit.tools.calendar

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

actual fun getMonthGridInfo(yearOffset: Int, monthOffset: Int): MonthGridInfo {
    val locale = Locale.getDefault()
    val todayCal = Calendar.getInstance()
    val todayKey = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        todayCal.get(Calendar.YEAR),
        todayCal.get(Calendar.MONTH) + 1,
        todayCal.get(Calendar.DAY_OF_MONTH)
    )

    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.add(Calendar.YEAR, yearOffset)
    cal.add(Calendar.MONTH, monthOffset)

    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val firstDayOffset = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY

    val monthTitle = SimpleDateFormat("LLLL yyyy", locale).format(cal.time).uppercase()

    return MonthGridInfo(
        year = year,
        month = month,
        monthTitle = monthTitle,
        daysInMonth = daysInMonth,
        firstDayOffset = firstDayOffset,
        todayKey = todayKey
    )
}

actual fun calendarNow(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(java.util.Date())
