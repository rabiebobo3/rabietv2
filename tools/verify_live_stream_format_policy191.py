#!/usr/bin/env python3
"""Keep HLS/TS fallback selection in framework-free Domain policy."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/playback/LiveStreamFormatPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/playback/LiveStreamFormatPolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/player/player/MainPlayer/MainPlayerSmart191.kt"
policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
adapter = ADAPTER.read_text(encoding="utf-8")
checks = {
    "Domain owns live stream format selection": "object LiveStreamFormatPolicy191" in policy and "fun alternateLiveUrl(url: String)" in policy,
    "App player adapter delegates and retains diagnostic fallback": "LiveStreamFormatPolicy191.alternateLiveUrl(u)" in adapter and "Diag.swallowed(e)" in adapter,
    "tests preserve live-only, extension priority and suffix behavior": all(name in test for name in (
        "switchesHlsToTransportStreamAndPreservesTheRemainingUrl",
        "switchesTransportStreamToHlsCaseInsensitivelyWithoutChangingOtherText",
        "preservesNonLiveAndUnknownFormatsAndKeepsHlsPriority")),
    "Domain policy has no platform dependency": not any(value in policy for value in ("import android.", "import androidx.")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"LIVE_STREAM_FORMAT_POLICY_191_PASS: {len(checks)} checks")
