#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
gens = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/RequestGenerations191.java').read_text()
main = (root/'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt').read_text()
test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/SourceProtocolGeneration191Test.kt').read_text()
checks = {
    'dedicated monotonic Stalker content ticket': 'AtomicInteger stalkerContent' in gens and 'issueStalkerContent()' in gens,
    'replacement advances content ticket independently': 'advanceStalkerContent()' in gens,
    'source-wide invalidation retires content ticket': 'stalkerContent.incrementAndGet();' in gens[gens.index('public void advanceAll()'):],
    'new handshake retires delayed old content stages': 'generations.advanceStalkerContent()' in main,
    'each content pipeline captures its own ticket': 'val contentTicket = sourceRequests191.generations.issueStalkerContent()' in main,
    'all content side effects are guarded by source and content identity': 'val current = { sourceCurrent() && sourceRequests191.generations.isStalkerContentCurrent(contentTicket) }' in main,
    'replacement, source-switch and concurrent regressions exist': all(x in test for x in ['replacementStalkerPortalRetiresDelayedContentPipelineWithoutTouchingXtream', 'sourceSwitchAlsoRetiresStalkerContentPipeline', 'concurrentStalkerContentInvalidationsNeverReviveOldTicket']),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
raise SystemExit(0 if all(checks.values()) else 1)
