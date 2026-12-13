package com.rabie.tv2

import com.rabie.tv2.compat.catalogue.OrderPolicy156
import org.junit.Assert.*;
import org.junit.Test;

class LegacyOrderRegression156Test {
    @Test fun reproducesOldLiteralVersusRegexBug() {
        val stored = "القسم الثاني|||القسم الأول"
        // Original Kotlin code used String.split(String), NOT split(Regex).
        val old = stored.split("\\|\\|\\|")
        assertEquals(listOf(stored), old)
        assertEquals(listOf("القسم الثاني", "القسم الأول"), OrderPolicy156.legacy(stored))
    }
    @Test fun persistedChannelOrderSurvivesFreshProviderList() {
        val saved = OrderPolicy156.legacy("9|||3|||7")
        assertEquals(listOf("9", "3", "7", "11"), OrderPolicy156.apply(listOf("3", "11", "7", "9"), saved))
    }
}
