import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.playback.PlaybackRecovery191
import com.rabie.tv2.domain.playback.LiveRecoveryWindow191
fun main() {
 val commands=PlaybackCommandOwner191()
 commands.beginSwitch("live-a")
 val recovery=PlaybackRecovery191(commands)
 val ticket=recovery.begin("live-watchdog", Int.MAX_VALUE)!!
 val window=LiveRecoveryWindow191()
 check(window.record("a",10_000L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 check(recovery.deliverIfCurrent(ticket) {})
 val stale=recovery.begin("live-watchdog", Int.MAX_VALUE)!!
 commands.beginSwitch("live-b")
 check(!recovery.deliverIfCurrent(stale) {})
 check(window.record("a",17_000L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 check(window.record("a",24_000L)==LiveRecoveryWindow191.Decision.REQUEST_RESCUE)
 println("PASS: playback generation lease + live watchdog policy integration (5 assertions)")
}
