package com.lockrion.corekit.tools.clock

import java.util.Calendar
import java.util.TimeZone
import kotlin.test.*

class ClockAndroidTest {
    private fun date(month: Int, day: Int, hour: Int, minute: Int = 0) = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear(); set(2026, month, day, hour, minute, 0)
    }
    @Test fun alarmToday() = assertEquals(date(Calendar.DECEMBER,24,9).timeInMillis, nextAlarmCalendar(CoreAlarm(1,9,0), date(Calendar.DECEMBER,24,8)).timeInMillis)
    @Test fun alarmTomorrow() = assertEquals(date(Calendar.DECEMBER,25,7).timeInMillis, nextAlarmCalendar(CoreAlarm(1,7,0), date(Calendar.DECEMBER,24,8)).timeInMillis)
    @Test fun alarmExactMinute() = assertEquals(date(Calendar.DECEMBER,25,8).timeInMillis, nextAlarmCalendar(CoreAlarm(1,8,0), date(Calendar.DECEMBER,24,8)).timeInMillis)
    @Test fun alarmRepeatMonday() = assertEquals(date(Calendar.DECEMBER,28,7).timeInMillis, nextAlarmCalendar(CoreAlarm(1,7,0,days=1), date(Calendar.DECEMBER,24,8)).timeInMillis)
    @Test fun alarmRepeatFriday() = assertEquals(date(Calendar.DECEMBER,25,7).timeInMillis, nextAlarmCalendar(CoreAlarm(1,7,0,days=16), date(Calendar.DECEMBER,24,8)).timeInMillis)
    @Test fun dallasWinter() = assertEquals("06:00", worldClockTimeAt("America/Chicago", date(Calendar.JANUARY,15,12).timeInMillis))
    @Test fun dallasSummer() = assertEquals("07:00", worldClockTimeAt("America/Chicago", date(Calendar.JULY,15,12).timeInMillis))
    @Test fun tokyo() = assertEquals("21:00", worldClockTimeAt("Asia/Tokyo", date(Calendar.JANUARY,15,12).timeInMillis))
    @Test fun warsawWinter() = assertEquals("13:00", worldClockTimeAt("Europe/Warsaw", date(Calendar.JANUARY,15,12).timeInMillis))
    @Test fun catalogZonesValid() {
        val zones = TimeZone.getAvailableIDs().toSet()
        assertTrue(worldCities.all { it.zone in zones }, worldCities.filter { it.zone !in zones }.toString())
    }
}
