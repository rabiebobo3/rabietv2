package com.rabie.tv2.domain.updates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicy191Test {
    @Test
    fun validatesInAppPartRange() {
        assertFalse(UpdatePolicy191.isInAppPartsValid(0))
        assertTrue(UpdatePolicy191.isInAppPartsValid(1))
        assertTrue(UpdatePolicy191.isInAppPartsValid(200))
        assertFalse(UpdatePolicy191.isInAppPartsValid(201))
    }

    @Test
    fun formatsUpdateDialogMessageWithSizeAndMode() {
        val inApp = UpdatePolicy191.formatUpdateDialogMessage(
            195, 512_000L, 4, "تحسينات", "داخلي", "خارجي"
        )
        assertEquals("إصدار جديد (195) متاح الآن — الحجم: 1MB.\nتحسينات\nداخلي", inApp)

        val external = UpdatePolicy191.formatUpdateDialogMessage(
            195, 0L, 0, "", "داخلي", "خارجي"
        )
        assertEquals("إصدار جديد (195) متاح الآن.\nخارجي", external)
    }

    @Test
    fun cleansQuotedBase64PartsAndRejectsEmptyOrNull() {
        assertEquals("YWJj", UpdatePolicy191.cleanBase64Part("  \"YWJj\" \n"))
        assertNull(UpdatePolicy191.cleanBase64Part("  \"\" "))
        assertNull(UpdatePolicy191.cleanBase64Part("null"))
        assertNull(UpdatePolicy191.cleanBase64Part(null))
    }

    @Test
    fun computesPartProgressAndApkGates() {
        assertEquals(0, UpdatePolicy191.partProgressPercent(0, 0))
        assertEquals(50, UpdatePolicy191.partProgressPercent(0, 2))
        assertEquals(99, UpdatePolicy191.partProgressPercent(1, 2))
        assertFalse(UpdatePolicy191.isApkFileComplete(999_999L))
        assertTrue(UpdatePolicy191.isApkFileComplete(1_000_000L))
        assertTrue(UpdatePolicy191.isApkNewerThanInstalled(-1, 191))
        assertFalse(UpdatePolicy191.isApkNewerThanInstalled(191, 191))
        assertTrue(UpdatePolicy191.isApkNewerThanInstalled(192, 191))
    }
}
