package com.rabie.tv2.features.login

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UpdateFeatureState191Test {
    @Test fun loginStateKeepsItsDefaultsAndTypedContinuation() {
        val login = LoginUpdateState191()
        assertNull(login.pendingInstallFile)
        assertNull(login.pendingNext)
        assertEquals("", login.urlExternal)

        var continued = false
        login.pendingInstallFile = File("login.apk")
        login.pendingNext = LoginContinuation191 { continued = true }
        login.urlExternal = "https://example.invalid/update.apk"
        assertEquals("login.apk", login.pendingInstallFile?.name)
        login.pendingNext?.run()
        assertTrue(continued)
        assertEquals("https://example.invalid/update.apk", login.urlExternal)
    }
}
