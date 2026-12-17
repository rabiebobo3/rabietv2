package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test
import com.rabie.tv2.domain.sources.StalkerLiveSnapshotRecovery191.Action

class StalkerLiveSnapshotRecovery191Test {
    @Test fun publishedIndexRecoversLiveInBackground() {
        val owner = StalkerLiveSnapshotRecovery191()
        owner.begin(true); owner.interrupt()
        assertEquals(Action.BACKGROUND_LIVE, owner.takeRetry()); assertEquals(Action.NONE, owner.takeRetry())
    }
    @Test fun unpublishedIndexOrSilentFlowRestartsContent() {
        val owner = StalkerLiveSnapshotRecovery191()
        owner.begin(false); owner.interrupt()
        assertEquals(Action.RESTART_CONTENT, owner.takeRetry())
    }
    @Test fun completedSnapshotDoesNotNeedRetry() {
        val owner = StalkerLiveSnapshotRecovery191()
        val ticket = owner.begin(true); owner.complete(ticket); owner.interrupt()
        assertEquals(Action.NONE, owner.takeRetry())
    }
    @Test fun staleCompletionCannotClearReplacementSnapshot() {
        val owner = StalkerLiveSnapshotRecovery191()
        val old = owner.begin(true); owner.interrupt(); assertEquals(Action.BACKGROUND_LIVE, owner.takeRetry())
        owner.begin(true); owner.complete(old); owner.interrupt()
        assertEquals(Action.BACKGROUND_LIVE, owner.takeRetry())
    }
    @Test fun repeatedInterruptPreservesPendingRecoveryAndHighestPriority() {
        val owner = StalkerLiveSnapshotRecovery191()
        owner.begin(false); owner.interrupt(); owner.begin(true); owner.interrupt(); owner.interrupt()
        assertEquals(Action.RESTART_CONTENT, owner.takeRetry())
    }
    @Test fun sourceResetDiscardsRecoveryAndOldCompletion() {
        val owner = StalkerLiveSnapshotRecovery191()
        val old = owner.begin(true); owner.interrupt(); owner.reset()
        val new = owner.begin(true); owner.complete(old); owner.interrupt()
        assertEquals(Action.BACKGROUND_LIVE, owner.takeRetry()); owner.complete(new)
        owner.interrupt(); assertEquals(Action.NONE, owner.takeRetry())
    }
    @Test fun idleInterruptDoesNotScheduleRecovery() {
        val owner = StalkerLiveSnapshotRecovery191(); owner.interrupt()
        assertEquals(Action.NONE, owner.takeRetry())
    }
    @Test fun publicationPromotesOnlyCurrentPipelineToBackgroundRecovery() {
        val owner = StalkerLiveSnapshotRecovery191()
        val old = owner.begin(false); owner.interrupt()
        assertEquals(Action.RESTART_CONTENT, owner.takeRetry())
        val current = owner.begin(false)
        owner.allowBackground(old); owner.interrupt()
        assertEquals(Action.RESTART_CONTENT, owner.takeRetry())
        val published = owner.begin(false)
        owner.allowBackground(published); owner.interrupt()
        assertEquals(Action.BACKGROUND_LIVE, owner.takeRetry())
        owner.complete(current)
    }
    @Test fun everyUnpublishedStageCanRestartAndStalePublicationCannotPromoteIt() {
        val owner = StalkerLiveSnapshotRecovery191()
        for (stage in listOf("genres", "movies", "series", "queued index UI")) {
            val ticket = owner.begin(false)
            owner.interrupt()
            owner.allowBackground(ticket)
            assertEquals(stage, Action.RESTART_CONTENT, owner.takeRetry())
        }
    }
}
