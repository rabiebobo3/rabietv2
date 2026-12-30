import com.rabie.tv2.domain.failover.FailoverPlaybackAdapter191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191

fun main() {
    val commands = PlaybackCommandOwner191()
    val adapter = FailoverPlaybackAdapter191(commands)
    var busy = true
    val old = adapter.begin("server-1") {}
    val current = adapter.begin("server-2") {}
    check(!adapter.finishIfCurrent(old) { busy = false })
    check(busy) { "stale failure cleared current failover busy state" }
    check(adapter.finishIfCurrent(current) { busy = false })
    check(!busy) { "current failure did not release its own busy state" }

    var initialBusy = true
    val initialGeneration = commands.generation()
    commands.beginSwitch("user-channel")
    check(!commands.deliverIfGeneration(initialGeneration) { initialBusy = false })
    check(initialBusy) { "pre-activation failure cleared state after user selection" }

    println("PASS: 3 failover release ownership assertions")
}
