# Continuation 58 — Failover atomic delivery evidence

- `FailoverAtomicDelivery58Harness.kt`: executable JVM regression. It creates a real `PlaybackCommandOwner191` and `FailoverPlaybackAdapter191`, supersedes a queued readiness callback with Stop, and asserts that stale readiness does not mutate busy/silent state or replay/advance.
- `readiness-tests.log`: all 17 focused poller test methods passed using a local assertion-compatible JUnit API stub and reflection runner (not Gradle/JUnit discovery).
- `domain-compile.log`: full Domain Kotlin production compilation completed successfully with JVM target 17. Existing warnings are unrelated legacy warnings.

Run harness:

```sh
kotlinc -jvm-target 17 \
  domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackCommandOwner191.kt \
  domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverPlaybackAdapter191.kt \
  domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverReadinessPoller.kt \
  docs/evidence/continuation-58-failover-atomic-delivery/FailoverAtomicDelivery58Harness.kt \
  -include-runtime -d /tmp/rabie58-failover-harness.jar
java -jar /tmp/rabie58-failover-harness.jar
```
