package com.rabie.tv2.features.updates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UpdateFeatureState191Test {
    @Test fun homeAndLoginStateAreIndependentAndKeepTheirDefaults() {
        val home = HomeUpdateState191()
        val login = LoginUpdateState191()
        assertNotSame(home, login)
        assertTrue(!home.updateCheckedThisOpen)
        assertNull(home.homePendingApk)
        assertNull(login.pendingInstallFile)
        assertNull(login.pendingNext)
        assertEquals("", login.urlExternal)
    }

    @Test fun stateRetainsPendingFilesAndTypedContinuation() {
        val home = HomeUpdateState191().apply { updateCheckedThisOpen = true; homePendingApk = File("home.apk") }
        var continued = false
        val login = LoginUpdateState191().apply {
            pendingInstallFile = File("login.apk")
            pendingNext = LoginContinuation191 { continued = true }
            urlExternal = "https://example.invalid/update.apk"
        }
        assertEquals("home.apk", home.homePendingApk?.name)
        assertEquals("login.apk", login.pendingInstallFile?.name)
        login.pendingNext?.run()
        assertTrue(continued)
        assertEquals("https://example.invalid/update.apk", login.urlExternal)
    }
}
