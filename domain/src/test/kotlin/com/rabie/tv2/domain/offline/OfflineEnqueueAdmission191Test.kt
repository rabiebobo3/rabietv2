package com.rabie.tv2.domain.offline

import com.rabie.tv2.domain.offline.OfflineEnqueueAdmission191.Decision
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineEnqueueAdmission191Test {
    @Test fun unrecordedKeyProceeds() = assertEquals(Decision.PROCEED, OfflineEnqueueAdmission191.decide(false, null))

    @Test fun liveRecordIsReportedAsAlreadyPresent() {
        for (s in listOf(OfflineDownloadStatus191.PENDING, OfflineDownloadStatus191.RUNNING, OfflineDownloadStatus191.PAUSED, OfflineDownloadStatus191.SUCCEEDED))
            assertEquals(Decision.ALREADY_PRESENT, OfflineEnqueueAdmission191.decide(true, s))
    }

    @Test fun failedOrUnknownRecordIsReportedAsPreviousFailure() {
        assertEquals(Decision.PREVIOUS_FAILED, OfflineEnqueueAdmission191.decide(true, OfflineDownloadStatus191.FAILED))
        assertEquals(Decision.PREVIOUS_FAILED, OfflineEnqueueAdmission191.decide(true, null))
    }

    @Test fun titlesAreTruncatedToStoredLimit() =
        assertEquals(240, OfflineEnqueueAdmission191.storedTitle("x".repeat(500)).length)

    @Test fun messagesWithUrlsOrPasswordsAreReplaced() {
        assertEquals(OfflineEnqueueAdmission191.GENERIC_FAILURE, OfflineEnqueueAdmission191.userMessage("failed http://u:p@h"))
        assertEquals(OfflineEnqueueAdmission191.GENERIC_FAILURE, OfflineEnqueueAdmission191.userMessage("Bad PASSWORD"))
        assertEquals(OfflineEnqueueAdmission191.GENERIC_FAILURE, OfflineEnqueueAdmission191.userMessage(null))
        assertEquals(OfflineEnqueueAdmission191.GENERIC_FAILURE, OfflineEnqueueAdmission191.userMessage("token=secret"))
        assertEquals("المساحة المتاحة لا تكفي لهذا التنزيل", OfflineEnqueueAdmission191.userMessage("المساحة المتاحة لا تكفي لهذا التنزيل"))
    }
}
