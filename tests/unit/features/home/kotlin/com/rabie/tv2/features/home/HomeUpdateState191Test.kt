package com.rabie.tv2.features.home

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HomeUpdateState191Test {
    @Test fun stateIsPerScreenAndKeepsLegacyDefaults() {
        val first = HomeUpdateState191()
        val second = HomeUpdateState191()
        assertTrue(!first.updateCheckedThisOpen)
        assertNull(first.homePendingApk)
        first.updateCheckedThisOpen = true
        first.homePendingApk = File("home.apk")
        assertTrue(second.updateCheckedThisOpen.not())
        assertNull(second.homePendingApk)
    }
}
