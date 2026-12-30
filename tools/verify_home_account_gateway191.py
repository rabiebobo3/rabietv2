#!/usr/bin/env python3
"""Guard Home account Firebase adapter ownership without invoking Gradle."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeAccountGateway191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomeAccount191.kt"
BUILD = ROOT / "feature/home/build.gradle"

module = MODULE.read_text(encoding="utf-8")
app = APP.read_text(encoding="utf-8")
build = BUILD.read_text(encoding="utf-8")
checks = {
    "Firebase account reads are owned by feature:home": "class HomeAccountGateway191" in module and "FirebaseDatabase" in module,
    "feature adapter does not reach App storage helpers": "com.rabie.tv2.core.storage" not in module and "firebaseString191" not in module,
    "legacy Firebase value conversion semantics are preserved": "c.getValue()" in module and "Objects.toString(raw).trim()" in module,
    "gateway preserves the users and servers field paths": all(x in module for x in ('getReference(\"users\")', 'child(\"expiry\")', 'child(\"server_id\")', 'child(\"blocked\")', 'getReference(\"servers\")', 'child(\"name\")')),
    "feature owns a versioned Firebase Database dependency": "implementation platform(libs.firebase.bom)" in build and "implementation libs.firebase.database" in build,
    "App account dialog consumes the module gateway without Firebase references": "accountGateway.load(user)" in app and "FirebaseDatabase" not in app,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit("HOME_ACCOUNT_GATEWAY_191_FAIL")
print(f"HOME_ACCOUNT_GATEWAY_191_PASS: {len(checks)} checks")
