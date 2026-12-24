package com.lockrion.corekit.tools.clock

actual fun scheduleSystemAlarm(alarm: CoreAlarm) { }
actual fun cancelSystemAlarm(alarmId: Int) { }
actual fun stopRingingAlarm() { }

actual fun worldClockTime(zone: String): String = "—"

actual fun scheduleTimer(seconds: Int) {}
actual fun cancelTimer() {}
actual fun nextAlarmMinutes(alarm: CoreAlarm): Int {
    val now = com.lockrion.corekit.platform.getRealDateTimeInfo().timeHHmm.split(":")
    val minute = (now.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (now.getOrNull(1)?.toIntOrNull() ?: 0)
    return (alarm.hour * 60 + alarm.minute - minute + 1440) % 1440
}

actual fun isClockRinging(): Boolean = false
