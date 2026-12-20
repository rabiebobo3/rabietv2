#!/usr/bin/env python3
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
runner = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/M3uRemoteDownloadRunner191.kt').read_text()
m3u = (ROOT / 'feature/src/main/java/com/rabie/tv2/features/sources/m3u/MainM3u.kt').read_text()
test = (ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/M3uRemoteDownloadRunner191Test.kt').read_text()
checks = {
    'runner remains Android-free': 'android.' not in runner and 'Activity' not in runner,
    'worker and callback scheduling are injected': 'executeWorker:' in runner and 'dispatchCallback:' in runner,
    'transport cancellation belongs to request lease': 'request.attachCancellation { downloader.cancel() }' in runner,
    'stale work is checked and stale file is deleted': 'request.isCurrent()' in runner and 'else file.delete()' in runner,
    'request is completed on success and failure paths': runner.count('request.complete()') >= 2,
    'production M3U path delegates remote workflow': 'M3uRemoteDownloadRunner191().start(' in m3u and 'downloader.download(url)' not in m3u,
    'lifecycle tests cover success stale cleanup and failure': all(x in test for x in ['transfersCurrentDownload', 'staleDownloadIsDeleted', 'downloadFailureIsDispatched']),
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'M3U_REMOTE_RUNNER_GUARD_PASS: {len(checks)}/{len(checks)}')
