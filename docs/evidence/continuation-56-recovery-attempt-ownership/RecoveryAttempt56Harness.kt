import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.playback.PlaybackRecovery191

fun main() {
    val commands = PlaybackCommandOwner191()
    commands.beginSwitch("live-A")
    val recovery = PlaybackRecovery191(commands)
    val old = recovery.begin("old-error", Int.MAX_VALUE) ?: error("old attempt missing")
    val current = recovery.begin("new-watchdog", Int.MAX_VALUE) ?: error("current attempt missing")
    check(!recovery.isCurrent(old)) { "old attempt remained current" }
    var count = 0
    check(!recovery.deliverIfCurrent(old) { count++ }) { "old attempt delivered" }
    check(recovery.isCurrent(current)) { "current attempt rejected" }
    check(recovery.deliverIfCurrent(current) { count++ }) { "current attempt did not deliver" }
    check(count == 1) { "unexpected delivery count: $count" }

    val resetCandidate = recovery.begin("before-reset", Int.MAX_VALUE) ?: error("reset candidate missing")
    recovery.reset()
    check(!recovery.isCurrent(resetCandidate)) { "reset did not invalidate old token" }
    check(!recovery.deliverIfCurrent(resetCandidate) { count++ }) { "reset candidate delivered" }

    val commandStale = recovery.begin("before-switch", Int.MAX_VALUE) ?: error("switch candidate missing")
    commands.beginSwitch("live-B")
    check(!recovery.isCurrent(commandStale)) { "command switch did not invalidate recovery" }
    check(!recovery.deliverIfCurrent(commandStale) { count++ }) { "old playback generation delivered" }
    println("PASS: same-generation supersession, reset invalidation, playback-generation invalidation, stale delivery rejection")
}
