package com.lockrion.corekit.tools.clock

import kotlin.test.*

class ClockModelsTest {
    @Test fun timerZero() = assertEquals("00:00", formatTimerSeconds(0))
    @Test fun timerNegative() = assertEquals("00:00", formatTimerSeconds(-1))
    @Test fun timerSeconds() = assertEquals("00:59", formatTimerSeconds(59))
    @Test fun timerMinute() = assertEquals("01:00", formatTimerSeconds(60))
    @Test fun timerHour() = assertEquals("1:00:00", formatTimerSeconds(3600))
    @Test fun timerLong() = assertEquals("23:59:59", formatTimerSeconds(86399))
    @Test fun stopwatchZero() = assertEquals("00:00.00", formatStopwatchMs(0))
    @Test fun stopwatchNegative() = assertEquals("00:00.00", formatStopwatchMs(-1))
    @Test fun stopwatchHundredths() = assertEquals("00:00.55", formatStopwatchMs(559))
    @Test fun stopwatchMinute() = assertEquals("01:00.00", formatStopwatchMs(60000))
    @Test fun stopwatchHour() = assertEquals("60:00.00", formatStopwatchMs(3600000))
    @Test fun alarmMidnight() = assertEquals("00:00", CoreAlarm(1,0,0).formattedTime())
    @Test fun alarmPadding() = assertEquals("07:05", CoreAlarm(1,7,5).formattedTime())
    @Test fun alarmRoundTrip() {
        val alarms = listOf(CoreAlarm(1,7,30,"Work|home",false,31,false,true), CoreAlarm(2,23,59))
        assertEquals(alarms, decodeClockAlarms(encodeClockAlarms(alarms)))
    }
    @Test fun alarmLegacy() = assertEquals(listOf(CoreAlarm(1,7,30,"Work",true)), decodeClockAlarms("1|7|30|true|Work"))
    @Test fun alarmInvalidHour() = assertTrue(decodeClockAlarms("1|24|30|true|Work").isEmpty())
    @Test fun alarmInvalidMinute() = assertTrue(decodeClockAlarms("1|7|60|true|Work").isEmpty())
    @Test fun alarmMalformed() = assertTrue(decodeClockAlarms("broken").isEmpty())
    @Test fun alarmEmpty() = assertTrue(decodeClockAlarms("").isEmpty())
    @Test fun cityDallas() = assertEquals("America/Chicago", worldCities.single { it.name == "Dallas" }.zone)
    @Test fun cityUniqueNames() = assertEquals(worldCities.size, worldCities.map { it.name }.distinct().size)
    @Test fun cityCatalogSize() = assertTrue(worldCities.size >= 200)
}
