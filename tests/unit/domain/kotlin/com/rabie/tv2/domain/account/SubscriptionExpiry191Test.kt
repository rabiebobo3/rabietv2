package com.rabie.tv2.domain.account

import java.util.Calendar;
import org.junit.Assert.*;
import org.junit.Test;

class SubscriptionExpiry191Test {
    private fun at(year: Int, month: Int, day: Int, hour: Int = 12): Long = Calendar.getInstance().apply {
        clear(); set(year, month - 1, day, hour, 0, 0)
    }.timeInMillis
    @Test fun acceptsAllLegacyDateSeparatorsAndOrders() {
        for (date in listOf("2026-09-12", "12-09-2026", "12/09/2026", "12.09.2026", " 12 / 09 / 2026 "))
            assertTrue(date, SubscriptionExpiry191.active(date, at(2026,9,12)))
    }
    @Test fun expiredDateIsRejected() { assertFalse(SubscriptionExpiry191.active("2026-09-11", at(2026,9,12))) }
    @Test fun futureDateIsActive() { assertTrue(SubscriptionExpiry191.active("2026-09-13", at(2026,9,12))) }
    @Test fun finalSecondIsInclusive() {
        val end = at(2026,9,12,23) + 3599000
        assertTrue(SubscriptionExpiry191.active("2026-09-12", end))
        assertFalse(SubscriptionExpiry191.active("2026-09-12", end + 1))
    }
    @Test fun legacyMalformedDatesRemainPermissive() {
        for (date in listOf("", "unknown", "2026-13-01", "01-01-1999", "32-01-2026", "1-2"))
            assertTrue(date, SubscriptionExpiry191.active(date, at(2026,9,12)))
    }
}
