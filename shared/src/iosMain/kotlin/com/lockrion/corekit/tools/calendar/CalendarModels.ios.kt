package com.lockrion.corekit.tools.calendar

actual fun getMonthGridInfo(yearOffset: Int, monthOffset: Int): MonthGridInfo {
    return MonthGridInfo(
        year = 2026,
        month = 12,
        monthTitle = "ДЕКАБРЬ 2026",
        daysInMonth = 31,
        firstDayOffset = 1,
        todayKey = "2026-12-23"
    )
}

actual fun calendarNow(): String = platform.Foundation.NSDateFormatter().apply { dateFormat = "yyyy-MM-dd HH:mm"; locale = platform.Foundation.NSLocale("en_US_POSIX") }.stringFromDate(platform.Foundation.NSDate())
