import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import java.util.concurrent.atomic.AtomicInteger

fun main() {
    val owner = PlaybackCommandOwner191()
    val first = owner.beginSwitch("episode-1")
    val cancelled = AtomicInteger()
    val completed = owner.registerCancellationHandle(first) { cancelled.incrementAndGet() }
        ?: error("registration rejected")
    completed.close()
    completed.close()
    owner.beginSwitch("episode-2")
    check(cancelled.get() == 0) { "completed request was cancelled later" }

    val second = owner.beginSwitch("episode-3")
    val active = owner.registerCancellationHandle(second) { cancelled.incrementAndGet() }
        ?: error("active registration rejected")
    owner.beginPause()
    check(cancelled.get() == 1) { "active request was not cancelled" }
    active.close()
    check(cancelled.get() == 1) { "close invoked cancellation twice" }

    val stale = owner.registerCancellationHandle(second) { cancelled.incrementAndGet() }
    check(stale == null) { "stale request registered cancellation" }
    println("PASS: 6 playback cancellation ownership assertions")
}
