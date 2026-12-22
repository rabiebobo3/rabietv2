package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.compat.RescueNames136
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RescueChannelIdentityPolicy191Test {
    @Test fun backupRowsMatchKeyNameOrLegacyAlternativeSeparatorsExactly() {
        val target = RescueNames136.normalize("AR Sports HD 1")
        assertTrue(RescueChannelIdentityPolicy191.matchesBackupChannel(
            BackupChannelIdentity191("other", "No match", "News|AR-Sports1,Extra،More"), target
        ))
        assertTrue(RescueChannelIdentityPolicy191.matchesBackupChannel(
            BackupChannelIdentity191("sports1", null, null), target
        ))
        assertFalse(RescueChannelIdentityPolicy191.matchesBackupChannel(
            BackupChannelIdentity191("other", "Sports HD 11", "News|Extra"), target
        ))
    }

    @Test fun panelRowsUseSharedAliasParserAndArabicDigitNormalization() {
        val target = RescueNames136.normalize("قناة ١")
        assertTrue(RescueChannelIdentityPolicy191.matchesPanelRescueChannel(
            PanelRescueChannelIdentity191("row", "News", "One; قناة ١\nExtra"), target
        ))
        assertTrue(RescueChannelIdentityPolicy191.matchesPanelRescueChannel(
            PanelRescueChannelIdentity191("قناة 1", null, null), target
        ))
        assertFalse(RescueChannelIdentityPolicy191.matchesPanelRescueChannel(
            PanelRescueChannelIdentity191("other", "News", "Different; Extra"), target
        ))
    }

    @Test fun blankTargetNeverMatchesEvenBlankCandidateValues() {
        assertFalse(RescueChannelIdentityPolicy191.matchesBackupChannel(
            BackupChannelIdentity191("", "", ""), ""
        ))
        assertFalse(RescueChannelIdentityPolicy191.matchesPanelRescueChannel(
            PanelRescueChannelIdentityPolicy191("", null, null), ""
        ))
    }
}
