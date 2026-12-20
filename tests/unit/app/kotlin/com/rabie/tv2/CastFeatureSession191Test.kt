package com.rabie.tv2

import com.rabie.tv2.features.cast.session.CastFeatureSession191
import org.junit.Assert.*
import org.junit.Test
import com.rabie.tv2.features.main.runtime.*

class CastFeatureSession191Test {
    @Test fun castSdkSessionOwnerIsNotSharedAcrossScreens() {
        val first = CastFeatureSession191()
        val second = CastFeatureSession191()
        assertNotSame(first.sdk, second.sdk)
        first.close()
        assertFalse(first.sdk.listenerReady)
        assertFalse(second.sdk.listenerReady)
    }
}
