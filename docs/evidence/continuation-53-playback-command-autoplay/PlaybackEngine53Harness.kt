import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.playback.PlaybackEngine191

fun main() {
    val owner = PlaybackCommandOwner191()
    val events = mutableListOf<String>()
    val engine = PlaybackEngine191<String>(owner, object : PlaybackEngine191.Port<String> {
        override fun assign(target: String) { events += "assign:$target" }
        override fun prepare(target: String) { events += "prepare:$target" }
        override fun play() { events += "play" }
        override fun pause() { events += "pause" }
        override fun stop() { events += "stop" }
    })

    val first = engine.select("channel-A")
    check(engine.runIfCurrent(first) { events += "prepare-gated" })
    check(engine.executePlay(first) { events += "play-gated" })
    check(!engine.runIfCurrent(first) { events += "stale-prepare" })
    check(events == listOf("prepare-gated", "play-gated")) { events }

    val stale = engine.select("channel-B")
    engine.select("channel-C")
    check(!engine.runIfCurrent(stale) { events += "stale-B" })
    check(!engine.executePlay(stale) { events += "stale-B-play" })

    engine.pause()
    check(owner.state() == PlaybackCommandOwner191.State.PAUSED)
    engine.stop()
    check(owner.state() == PlaybackCommandOwner191.State.STOPPED)
    owner.close()
    check(owner.state() == PlaybackCommandOwner191.State.DESTROYED)
    println("PASS: 9 playback command ownership assertions")
}
