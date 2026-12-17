import com.rabie.tv2.domain.playback.PlaybackCommandOwner191

fun main() {
    val owner = PlaybackCommandOwner191()
    val selected = owner.beginSwitch("vod-a")
    check(owner.isGenerationCurrent(selected.generation))

    owner.beginStop()
    val resumeGeneration = owner.generation()
    owner.onForeground()
    check(owner.isGenerationCurrent(resumeGeneration)) // normal stop/start resume remains valid

    owner.beginSwitch("vod-b")
    check(!owner.isGenerationCurrent(resumeGeneration)) // a newer selection cancels delayed reprepare

    val latest = owner.generation()
    check(owner.isGenerationCurrent(latest))
    owner.close()
    check(!owner.isGenerationCurrent(latest)) // destroy invalidates queued callbacks

    println("PASS: 5 playback resume-generation assertions")
}
