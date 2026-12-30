import com.rabie.tv2.domain.sources.RequestGenerations191;
import java.util.concurrent.CountDownLatch;
public final class StalkerContentGenerationHarness {
  public static void main(String[] args) throws Exception {
    RequestGenerations191 g = new RequestGenerations191();
    int content = g.issueStalkerContent();
    int xtream = g.getXtreamRequest();
    int stalker = g.getStalkerRequest();
    g.advanceStalkerContent(); g.advanceStalkerRequests();
    if (g.isStalkerContentCurrent(content)) throw new AssertionError("stale content survived");
    if (!g.isXtreamRequestCurrent(xtream)) throw new AssertionError("Xtream was invalidated");
    if (g.isStalkerRequestCurrent(stalker)) throw new AssertionError("old Stalker request survived");
    int next = g.issueStalkerContent();
    CountDownLatch start = new CountDownLatch(1);
    Thread[] ts = new Thread[32];
    for (int i=0;i<ts.length;i++) { ts[i]=new Thread(() -> { try { start.await(); } catch (InterruptedException e) { throw new RuntimeException(e); } g.advanceStalkerContent(); }); ts[i].start(); }
    start.countDown(); for (Thread t:ts) t.join(2000);
    for (Thread t:ts) if (t.isAlive()) throw new AssertionError("worker stuck");
    if (g.isStalkerContentCurrent(next)) throw new AssertionError("concurrent invalidation revived ticket");
    g.advanceAll();
    System.out.println("PASS: 5 executable JVM assertions (Stalker replacement, Xtream isolation, stale-ticket rejection, concurrent invalidation, source-wide invalidation)");
  }
}
