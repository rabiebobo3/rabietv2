import com.rabie.tv2.domain.playback.PlaybackCommandOwner191

fun main() {
    val owner = PlaybackCommandOwner191()
    owner.beginSwitch("channel-a")
    val pause = owner.beginPause()
    check(owner.beginPlayIfCurrent(pause) == null) { "pause ticket was promoted" }
    check(owner.state() == PlaybackCommandOwner191.State.PAUSED)

    owner.beginSwitch("channel-b")
    val stop = owner.beginStop()
    check(owner.beginPlayIfCurrent(stop) == null) { "stop ticket was promoted" }
    check(owner.state() == PlaybackCommandOwner191.State.STOPPED)

    val selection = owner.beginSwitch("channel-c")
    val play = owner.beginPlayIfCurrent(selection)
    check(play != null && play.command == PlaybackCommandOwner191.Command.PLAY)
    check(!owner.isCurrent(selection) && owner.isCurrent(play))
    check(owner.beginPlayIfCurrent(selection) == null) { "selection promoted twice" }
    println("PASS: 4 playback command promotion assertions")
}
