import com.rabie.tv2.domain.recovery.LiveRecoveryWindow191
fun main() {
 val p=LiveRecoveryWindow191()
 check(p.record("a",10000L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 check(p.record("a",16999L)==LiveRecoveryWindow191.Decision.COOLDOWN)
 check(p.record("a",17000L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 check(p.record("a",24000L)==LiveRecoveryWindow191.Decision.REQUEST_RESCUE)
 check(p.record("b",24001L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 val q=LiveRecoveryWindow191()
 check(q.record("x",10000L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 check(q.record("x",17000L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 check(q.record("x",137001L)==LiveRecoveryWindow191.Decision.RETRY_SOURCE)
 println("PASS: LiveRecoveryWindow191 executable scenarios (8 assertions)")
}
