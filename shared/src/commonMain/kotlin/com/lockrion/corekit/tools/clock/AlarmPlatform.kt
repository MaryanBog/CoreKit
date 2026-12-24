package com.lockrion.corekit.tools.clock

data class CoreAlarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val days: Int = 0,
    val sound: Boolean = true,
    val vibration: Boolean = true
) {
    fun formattedTime(): String {
        val hh = if (hour < 10) "0$hour" else "$hour"
        val mm = if (minute < 10) "0$minute" else "$minute"
        return "$hh:$mm"
    }
}

expect fun scheduleSystemAlarm(alarm: CoreAlarm)
expect fun cancelSystemAlarm(alarmId: Int)
expect fun stopRingingAlarm()

expect fun scheduleTimer(seconds: Int)
expect fun cancelTimer()
expect fun nextAlarmMinutes(alarm: CoreAlarm): Int

expect fun isClockRinging(): Boolean
