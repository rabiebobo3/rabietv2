import com.rabie.tv2.domain.failover.FailoverPlaybackAdapter191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.failover.FailoverReadinessPoller

private class FakePort : FailoverReadinessPoller.Port {
    override var busy = true
    override var silent = true
    val tasks = mutableListOf<Runnable>()
    val events = mutableListOf<String>()
    override fun catalogueSize() = 4
    override fun later(task: Runnable, delayMillis: Long) { tasks += task }
    override fun cancel(task: Runnable) { tasks.remove(task) }
    override fun replay(name: String, type: String, position: Long) { events += "replay" }
    override fun next(reason: String) { events += "next" }
}

fun main() {
    val commands = PlaybackCommandOwner191()
    val playback = FailoverPlaybackAdapter191(commands)
    val lease = playback.begin("failover-target") {}
    val port = FakePort()
    var finished = 0
    val poller = FailoverReadinessPoller(
        port,
        valid = { playback.isCurrent(lease) },
        onFinished = { finished++ },
        deliverIfCurrent = { action -> playback.deliverIfCurrent(lease, action) }
    )
    poller.start("channel", "live", 0L)
    check(port.tasks.size == 1)
    // Simulate Stop winning after the Handler dequeues the poll but before it commits effects.
    val queued = port.tasks.removeAt(0)
    commands.beginStop()
    queued.run()
    check(port.busy) { "stale readiness must not clear failover busy" }
    check(port.silent) { "stale readiness must not mutate silent state" }
    check(port.events.isEmpty()) { "stale readiness must not replay or advance" }
    check(finished == 1) { "completion must release registration once" }
    println("FAILOVER_ATOMIC_DELIVERY_58_PASS")
}
