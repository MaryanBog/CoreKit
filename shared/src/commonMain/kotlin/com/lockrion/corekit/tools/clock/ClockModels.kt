package com.lockrion.corekit.tools.clock

enum class ClockTab {
    TIME,
    ALARM,
    TIMER,
    STOPWATCH,
    WORLD
}

data class ClockToolState(
    val selectedTab: ClockTab = ClockTab.TIME,
    // Будильники
    val alarms: List<CoreAlarm> = emptyList(),
    // Таймер
    val timerTotalSec: Int = 300,
    val timerRemainingSec: Int = 300,
    val isTimerRunning: Boolean = false,
    // Секундомер
    val stopwatchElapsedMs: Long = 0L,
    val isStopwatchRunning: Boolean = false,
    val laps: List<Long> = emptyList()
)

fun formatTimerSeconds(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    val mm = if (m < 10) "0$m" else "$m"
    val ss = if (s < 10) "0$s" else "$s"
    return if (h > 0) "$h:$mm:$ss" else "$mm:$ss"
}

fun formatStopwatchMs(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSec = safe / 1000L
    val m = totalSec / 60L
    val s = totalSec % 60L
    val hundredths = (safe % 1000L) / 10L
    val mm = if (m < 10) "0$m" else "$m"
    val ss = if (s < 10) "0$s" else "$s"
    val cc = if (hundredths < 10) "0$hundredths" else "$hundredths"
    return "$mm:$ss.$cc"
}

fun loadClockAlarms(): List<CoreAlarm> = decodeClockAlarms(com.lockrion.corekit.hub.readDeskSetting("clockAlarms").orEmpty())

internal fun decodeClockAlarms(raw: String): List<CoreAlarm> = raw.lineSequence().mapNotNull { line ->
    val fields = line.split("|", limit = 8)
    if (fields.size != 5 && fields.size != 8) return@mapNotNull null
    val id = fields[0].toIntOrNull() ?: return@mapNotNull null
    val hour = fields[1].toIntOrNull()?.takeIf { it in 0..23 } ?: return@mapNotNull null
    val minute = fields[2].toIntOrNull()?.takeIf { it in 0..59 } ?: return@mapNotNull null
    if (fields.size == 5) CoreAlarm(id, hour, minute, fields[4], fields[3] == "true")
    else CoreAlarm(id, hour, minute, fields[7], fields[3] == "true", fields[4].toIntOrNull()?.coerceIn(0, 127) ?: 0, fields[5] == "true", fields[6] == "true")
}.toList()

fun saveClockAlarms(alarms: List<CoreAlarm>) {
    com.lockrion.corekit.hub.writeDeskSetting("clockAlarms", encodeClockAlarms(alarms))
}

internal fun encodeClockAlarms(alarms: List<CoreAlarm>): String = alarms.joinToString("\n") {
        "${it.id}|${it.hour}|${it.minute}|${it.isEnabled}|${it.days}|${it.sound}|${it.vibration}|${it.label.replace('\n', ' ').replace('\r', ' ')}"
    }

fun nextAlarmDelay(alarm: CoreAlarm): Int = nextAlarmMinutes(alarm)

expect fun worldClockTime(zone: String): String
