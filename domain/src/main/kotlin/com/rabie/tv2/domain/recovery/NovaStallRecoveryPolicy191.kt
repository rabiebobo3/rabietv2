package com.rabie.tv2.domain.recovery

/** Pure timing and three-stage selection policy for App-hosted Nova stall recovery. */
object NovaStallRecoveryPolicy191 {
    enum class Action { NEXT_CANDIDATE, NO_CANDIDATE, RECONNECT_AND_REFETCH, DELAYED_REFETCH }

    data class Decision(val step: Int, val action: Action)

    fun insideCloseCooldown(nowMillis: Long, closedAtMillis: Long): Boolean =
        closedAtMillis > 0L && nowMillis - closedAtMillis < 60000L

    fun nextStep(currentStep: Int, hasNextCandidate: Boolean): Decision {
        val step = (currentStep % 3) + 1
        val action = when (step) {
            1 -> if (hasNextCandidate) Action.NEXT_CANDIDATE else Action.NO_CANDIDATE
            2 -> Action.RECONNECT_AND_REFETCH
            else -> Action.DELAYED_REFETCH
        }
        return Decision(step, action)
    }
}
