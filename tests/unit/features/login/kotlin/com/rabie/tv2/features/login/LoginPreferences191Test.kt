package com.rabie.tv2.features.login

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class LoginPreferences191Test {
    private lateinit var context: Context

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("fb_session", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test fun emptySessionUsesCompatibilityDefaults() {
        val preferences = LoginPreferences191(context)
        assertFalse(preferences.hasSession())
        assertEquals("", preferences.username())
        assertEquals("", preferences.password())
        assertEquals("", preferences.sessionToken())
    }

    @Test fun sessionFieldsPersistAndClearTogether() {
        val preferences = LoginPreferences191(context)
        preferences.saveSession("sami", "pass-123", "token-456")
        assertTrue(preferences.hasSession())
        assertEquals("sami", preferences.username())
        assertEquals("pass-123", preferences.password())
        assertEquals("token-456", preferences.sessionToken())
        preferences.clearSession()
        assertFalse(preferences.hasSession())
        assertEquals("", preferences.username())
        assertEquals("", preferences.password())
        assertEquals("", preferences.sessionToken())
    }
}
