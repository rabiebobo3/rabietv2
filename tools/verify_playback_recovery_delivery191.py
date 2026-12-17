#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
source = root / 'app/src/main/java/com/rabie/tv2/features/playback/recovery/MainLiveRecovery.kt'
text = source.read_text(encoding='utf-8')
checks = {
    'live error delayed retry uses atomic recovery delivery': 'playbackRecovery191.deliverIfCurrent(recoveryAttempt)' in text,
    'watchdog delayed reprepare uses atomic recovery delivery': text.count('playbackRecovery191.deliverIfCurrent(recoveryAttempt)') >= 4,
    'watchdog recovery identity includes active source': 'sourceRuntime191.activeServerId + "|" + playbackResources191.currentCh.id' in text,
    'live error delayed retry retains channel identity guard': 'liveKey136() == key && playbackResources191.exoPlayer?.playerError != null' in text,
    'watchdog delayed reprepare retains channel identity guard': 'liveKey136() == key) reprepareCurrent()' in text,
    'legacy watchdog cadence remains unchanged': 'postDelayed(this, 6000)' in text,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'PLAYBACK_RECOVERY_DELIVERY_GUARD: {len(checks)-len(failed)}/{len(checks)}')
if failed:
    raise SystemExit(1)
