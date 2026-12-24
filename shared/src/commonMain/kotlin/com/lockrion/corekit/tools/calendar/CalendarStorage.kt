package com.lockrion.corekit.tools.calendar

import com.lockrion.corekit.hub.readDeskSetting
import com.lockrion.corekit.hub.writeDeskSetting

internal fun encodeCalendarEvents(events: List<CalendarEvent>): String = buildString {
    fun field(s: String) { append(s.length); append(':'); append(s) }
    field(events.size.toString())
    events.forEach { e -> listOf(e.id.toString(), e.dateKey, e.time, e.title, e.description, e.endTime, e.allDay.toString(), e.repeat.toString(), e.color.toString()).forEach { field(it) } }
}
internal fun decodeCalendarEvents(raw: String): List<CalendarEvent> = runCatching {
    var pos = 0
    fun field(): String {
        val colon = raw.indexOf(':', pos); require(colon >= pos)
        val n = raw.substring(pos, colon).toInt(); pos = colon + 1
        require(n >= 0 && n <= raw.length - pos)
        return raw.substring(pos, pos+n).also { pos += n }
    }
    List(field().toInt().also { require(it in 0..raw.length) }) {
        CalendarEvent(field().toLong(), field(), field(), field(), field(), field(), field().toBoolean(), field().toInt(), field().toInt())
    }.also { require(pos == raw.length) }
}.getOrDefault(emptyList())

fun saveCalendarEvents(events: List<CalendarEvent>) = writeDeskSetting("calendarV1", encodeCalendarEvents(events))
fun loadCalendarEvents(): List<CalendarEvent> = decodeCalendarEvents(readDeskSetting("calendarV1").orEmpty())

fun validEventTime(s: String): Boolean = s.length == 5 && s[2] == ':' && (s.take(2).toIntOrNull() ?: -1) in 0..23 && (s.takeLast(2).toIntOrNull() ?: -1) in 0..59
private fun leap(y: Int) = y % 4 == 0 && (y % 100 != 0 || y % 400 == 0)
private fun ordinal(s: String): Long {
    val (y,m,d) = s.split('-').map { it.toInt() }
    val a = y.toLong()-1
    val months = listOf(31, if (leap(y)) 29 else 28,31,30,31,30,31,31,30,31,30,31)
    return a*365+a/4-a/100+a/400+months.take(m-1).sum()+d
}
fun CalendarEvent.occursOn(day: String): Boolean {
    if (day < dateKey) return false
    return when(repeat) {
        1 -> true
        2 -> (ordinal(day)-ordinal(dateKey)) % 7L == 0L
        3 -> day.takeLast(2) == dateKey.takeLast(2)
        4 -> day.substring(5) == dateKey.substring(5)
        else -> day == dateKey
    }
}
fun nextDate(day: String): String {
    var (y,m,d) = day.split('-').map { it.toInt() }
    val days = listOf(31,if(leap(y)) 29 else 28,31,30,31,30,31,31,30,31,30,31)
    if (++d > days[m-1]) { d=1; if (++m > 12) { m=1; y++ } }
    return "${y.toString().padStart(4,'0')}-${m.toString().padStart(2,'0')}-${d.toString().padStart(2,'0')}"
}
fun upcomingCalendarEvents(events: List<CalendarEvent>, today: String, time: String): List<CalendarEvent> = events.mapNotNull { e ->
    var day = maxOf(today,e.dateKey)
    var found: CalendarEvent? = null
    if (e.repeat == 0) {
        if (e.dateKey > today || (e.dateKey == today && (e.allDay || e.time >= time))) found = e
    } else {
        repeat(3000) {
            if (found == null && e.occursOn(day) && (day > today || e.allDay || e.time >= time)) found = e.copy(dateKey=day)
            if (found == null) day = nextDate(day)
        }
    }
    found
}.sortedWith(compareBy({it.dateKey},{if(it.allDay) "" else it.time}))
expect fun calendarNow(): String
