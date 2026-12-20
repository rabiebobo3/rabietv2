package com.rabie.tv2.domain.search

import org.junit.Assert.*;
import org.junit.Test;
class SearchSession191Test {
    @Test fun arabicNormalizationKeepsLegacyBehavior() {
        val s = SearchSession191()
        assertEquals("اهلا وسهلا", s.normAr("أَهْلًا وَسَهْلًا"))
        assertEquals("اهوي", s.normAr("إةؤى"))
    }
    @Test fun cachedNormalizationHasSameResult() {
        val s = SearchSession191()
        assertEquals(s.normAr("قَنَاة"), s.normAr("قَنَاة"))
    }
    @Test fun latinPhoneticsKeepExistingMapping() {
        assertEquals("kkjks12", SearchSession191().latinPh("CQGX 12"))
    }
    @Test fun matchingRemainsSymmetricAndBounded() {
        val s = SearchSession191()
        assertEquals(1f, s.lcsRatio("sport", "sport"))
        assertEquals(0f, s.lcsRatio("", "sport"))
        assertEquals(s.lcsRatio("sports", "sport"), s.lcsRatio("sport", "sports"))
        assertEquals(0f, s.lcsRatio("a".repeat(1000), "a".repeat(1000)))
    }
    @Test fun newQueryRevokesOldDelayedActions() {
        val s = SearchSession191(); val first = s.begin()
        assertTrue(s.isCurrent(first)); val second = s.begin()
        assertFalse(s.isCurrent(first)); assertTrue(s.isCurrent(second))
    }
    @Test fun modeChangeInvalidatesVoiceAutoplayAndOldActions() {
        val s = SearchSession191(); val ticket = s.begin(); s.voiceAutoPlay = true
        s.invalidate(); assertFalse(s.voiceAutoPlay); assertFalse(s.isCurrent(ticket))
    }
    @Test fun closingNeverAcceptsLateDelivery() {
        val s = SearchSession191(); val ticket = s.begin(); s.close()
        assertFalse(s.isCurrent(ticket)); assertFalse(s.isCurrent(s.begin()))
    }
    @Test fun screensDoNotShareVoiceStateOrIdentity() {
        val first = SearchSession191(); val second = SearchSession191(); first.voiceAutoPlay = true
        assertFalse(second.voiceAutoPlay); val ticket = second.begin(); first.close(); assertTrue(second.isCurrent(ticket))
    }
    @Test fun voiceResultIsAcceptedOnlyOnce() {
        val s = SearchSession191(); val code = s.beginVoiceRequest()!!
        assertTrue(s.consumeVoiceResult(code)); assertFalse(s.consumeVoiceResult(code))
    }
    @Test fun oldRecognizerCannotConsumeNewRecognizerRequest() {
        val s = SearchSession191(); val old = s.beginVoiceRequest()!!; val next = s.beginVoiceRequest()!!
        assertNotEquals(old, next); assertFalse(s.consumeVoiceResult(old)); assertTrue(s.consumeVoiceResult(next))
    }
    @Test fun typingRevokesRecognitionBeforeItDeliversText() {
        val s = SearchSession191(); val code = s.beginVoiceRequest()!!; s.begin()
        assertFalse(s.consumeVoiceResult(code))
    }
    @Test fun newSearchGenerationDiscardsPendingVoiceDeliveryImmediately() {
        val s = SearchSession191()
        val stale = s.beginVoiceRequest()!!
        val ticket = s.begin()
        assertTrue(s.isCurrent(ticket))
        assertFalse(s.consumeVoiceResult(stale))
        val fresh = s.beginVoiceRequest()!!
        assertNotEquals(stale, fresh)
        assertTrue(s.consumeVoiceResult(fresh))
    }
    @Test fun invalidationDiscardsPendingPermissionDeliveryImmediately() {
        val s = SearchSession191()
        val stalePermission = s.beginVoiceRequest(permission = true)!!
        s.invalidate()
        assertFalse(s.consumeVoiceResult(stalePermission, permission = true))
        val freshPermission = s.beginVoiceRequest(permission = true)!!
        assertNotEquals(stalePermission, freshPermission)
        assertTrue(s.consumeVoiceResult(freshPermission, permission = true))
    }
    @Test fun modeOrSourceChangeRevokesPermissionDelivery() {
        val s = SearchSession191(); val code = s.beginVoiceRequest(true)!!; s.invalidate()
        assertFalse(s.consumeVoiceResult(code, true))
    }
    @Test fun permissionCannotConsumeRecognizerAndViceVersa() {
        val s = SearchSession191(); val code = s.beginVoiceRequest(true)!!
        assertFalse(s.consumeVoiceResult(code)); assertTrue(s.consumeVoiceResult(code, true))
        val next = s.beginVoiceRequest()!!; assertFalse(s.consumeVoiceResult(next, true)); assertTrue(s.consumeVoiceResult(next))
    }
    @Test fun closedScreenRejectsNewAndPendingRecognition() {
        val s = SearchSession191(); val code = s.beginVoiceRequest()!!; s.close()
        assertNull(s.beginVoiceRequest()); assertFalse(s.consumeVoiceResult(code))
    }
    @Test fun failedLaunchCancelsWithoutReusingCode() {
        val s = SearchSession191(); val old = s.beginVoiceRequest()!!; s.cancelVoiceRequest()
        assertFalse(s.consumeVoiceResult(old)); assertNotEquals(old, s.beginVoiceRequest())
    }
    @Test fun exhaustedRequestCodesFailClosedWithoutWrapping() {
        val s = SearchSession191(); val codes = (0..0x3fff).map { s.beginVoiceRequest()!! }
        assertEquals(codes.size, codes.toSet().size); assertNull(s.beginVoiceRequest())
    }
}
