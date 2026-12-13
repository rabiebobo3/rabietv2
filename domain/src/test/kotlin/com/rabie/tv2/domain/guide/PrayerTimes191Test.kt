package com.rabie.tv2.domain.guide

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test

class PrayerTimes191Test {
    @Test fun normalizationWrapsBothDirections() { assertEquals(23.5, PrayerTimes191.raa(-0.5), 0.0); assertEquals(1.0, PrayerTimes191.raa(49.0), 0.0) }
    @Test fun unavailableTimeKeepsLegacyPlaceholder() { assertEquals("--:--", PrayerTimes191.fmt(Double.NaN)); assertEquals(-1, PrayerTimes191.toMin(Double.NaN)) }
    @Test fun formattingRetainsMinuteRoundingAndMidnightWrap() { assertEquals("00:00", PrayerTimes191.fmt(23.9999)); assertEquals("12:30", PrayerTimes191.fmt(12.5)); assertEquals(750, PrayerTimes191.toMin(12.5)) }
    @Test fun algerianPrayerSequenceRemainsChronological() {
        val cal = Calendar.getInstance().apply { clear(); set(2026,8,12,12,0,0) }
        val times = PrayerTimes191.compute(36.1911, 5.4137, cal)
        assertEquals(6, times.size); assertTrue(times.all { it.isFinite() })
        assertTrue(times.toList().zipWithNext().all { (a,b) -> a < b })
    }
    @Test fun calculationDoesNotMutateItsCalendar() {
        val cal = Calendar.getInstance(); val before = cal.timeInMillis
        PrayerTimes191.compute(36.1911,5.4137,cal); assertEquals(before,cal.timeInMillis)
    }
}
