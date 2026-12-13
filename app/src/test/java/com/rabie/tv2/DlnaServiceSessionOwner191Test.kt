package com.rabie.tv2

import android.content.Context
import com.rabie.tv2.features.dlna.live.DlnaServiceSessionOwner191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DlnaServiceSessionOwner191Test {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test fun metadataIsOwnedIndependentlyWithLegacyDefaults() {
        val owner = DlnaServiceSessionOwner191()
        assertEquals("", owner.lastControlUrl)
        assertEquals("urn:schemas-upnp-org:service:AVTransport:1", owner.lastServiceType)
        assertEquals("", owner.lastTitle)
        owner.lastControlUrl = "http://192.0.2.10/control"
        owner.lastServiceType = "urn:test:AVTransport:1"
        owner.lastTitle = "Test channel"
        assertEquals("http://192.0.2.10/control", owner.lastControlUrl)
        assertEquals("urn:test:AVTransport:1", owner.lastServiceType)
        assertEquals("Test channel", owner.lastTitle)
    }

    @Test fun powerResourcesAreAcquiredAndReleasedByTheSameOwner() {
        val owner = DlnaServiceSessionOwner191()
        owner.acquireWakeLock(context)
        owner.acquireWifiLock(context)
        assertTrue(owner.wakeLockHeld)
        assertTrue(owner.wifiLockHeld)
        owner.releaseWifiLock()
        assertFalse(owner.wifiLockHeld)
        owner.releaseWakeLock()
        assertFalse(owner.wakeLockHeld)
        owner.destroyLocks()
        owner.destroyLocks()
        assertFalse(owner.wifiLockHeld)
        assertFalse(owner.wakeLockHeld)
    }
}
