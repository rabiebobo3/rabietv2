#!/usr/bin/env python3
"""Ensures Android binding context adapters are owned by lifecycle core, not the app host."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CORE = ROOT / "core/lifecycle/src/main/java/com/rabie/tv2/core/lifecycle/AndroidBindingContexts191.kt"
OLD = ROOT / "app/src/main/java/com/rabie/tv2/core/lifecycle/AndroidScreenHost191.kt"
text = CORE.read_text(encoding="utf-8")
checks = {
    "Android context adapters are physically owned by lifecycle core": CORE.is_file() and not OLD.exists(),
    "host wrappers are public for consuming app adapters": "abstract class AndroidWindowContext191" in text and "abstract class AndroidBindingContext191" in text,
    "shared host contracts remain the only constructor dependency": "AndroidWindowContext191(private val androidHost: AndroidWindowHost191)" in text and "AndroidBindingContext191(private val lifecycleHost: AndroidScreenHost191)" in text,
    "moved adapter does not depend on app feature implementations": "com.rabie.tv2.features." not in text and "com.rabie.tv2.application." not in text,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"ANDROID_HOST_CONTEXT_OWNER_191_PASS: {len(checks)} checks")
