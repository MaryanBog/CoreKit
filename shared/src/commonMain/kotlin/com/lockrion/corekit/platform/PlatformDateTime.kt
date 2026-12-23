package com.lockrion.corekit.platform

data class RealDateTimeInfo(
    val timeHHmm: String,
    val secondsSS: String,
    val dayNumber: String,
    val monthAndWeekday: String
)

expect fun getRealDateTimeInfo(): RealDateTimeInfo
