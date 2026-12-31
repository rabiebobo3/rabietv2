package com.rabie.tv2.domain.sources

/** Which adapter effect is appropriate after primary-live handling for the current rescue state. */
data class FailoverRescueDecision191(
    val action: Action,
    val resetRequest: Boolean
) {
    enum class Action { NOT_APPLICABLE, REQUEST_IN_PROGRESS, PLAY_NEXT, EXHAUSTED, FETCH_LINKS }
}

/** Pure ordering policy for failover rescue state; Firebase, playback and timers stay in App. */
object FailoverRescuePolicy191 {
    fun decide(
        eligibleLiveChannel: Boolean,
        sameRequest: Boolean,
        requestBusy: Boolean,
        nextLinkAvailable: Boolean,
        hasMatchedLinks: Boolean
    ): FailoverRescueDecision191 {
        if (!eligibleLiveChannel) {
            return FailoverRescueDecision191(FailoverRescueDecision191.Action.NOT_APPLICABLE, resetRequest = false)
        }
        val reset = !sameRequest
        if (!reset && requestBusy) {
            return FailoverRescueDecision191(FailoverRescueDecision191.Action.REQUEST_IN_PROGRESS, resetRequest = false)
        }
        if (!reset && nextLinkAvailable) {
            return FailoverRescueDecision191(FailoverRescueDecision191.Action.PLAY_NEXT, resetRequest = false)
        }
        if (!reset && hasMatchedLinks) {
            return FailoverRescueDecision191(FailoverRescueDecision191.Action.EXHAUSTED, resetRequest = false)
        }
        return FailoverRescueDecision191(FailoverRescueDecision191.Action.FETCH_LINKS, resetRequest = reset)
    }
}
