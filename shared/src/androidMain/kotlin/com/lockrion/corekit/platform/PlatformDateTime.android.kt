package com.lockrion.corekit.platform

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun getRealDateTimeInfo(): RealDateTimeInfo {
    val now = Date()
    val locale = Locale.getDefault()
    return RealDateTimeInfo(
        timeHHmm = SimpleDateFormat("HH:mm", locale).format(now),
        secondsSS = SimpleDateFormat("ss", locale).format(now),
        dayNumber = SimpleDateFormat("d", locale).format(now),
        monthAndWeekday = SimpleDateFormat("LLLL • EE", locale).format(now).uppercase()
    )
}
