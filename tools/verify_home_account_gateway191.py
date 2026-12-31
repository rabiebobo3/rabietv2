#!/usr/bin/env python3
"""Guard Home account Firebase adapter ownership without invoking Gradle."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeAccountGateway191.kt"
POLICY = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeAccount191.kt"
HOST = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeAccountHost191.kt"
PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
APP_HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentationFeatureHost191.kt"
BUILD = ROOT / "feature/home/build.gradle"

module = MODULE.read_text(encoding="utf-8")
policy = POLICY.read_text(encoding="utf-8")
host = HOST.read_text(encoding="utf-8")
presentation = PRESENTATION.read_text(encoding="utf-8")
app_host = APP_HOST.read_text(encoding="utf-8")
build = BUILD.read_text(encoding="utf-8")
checks = {
    "Firebase account reads are owned by feature:home": "class HomeAccountGateway191" in module and "FirebaseDatabase" in module,
    "feature adapter does not reach App storage helpers": "com.rabie.tv2.core.storage" not in module and "firebaseString191" not in module,
    "legacy Firebase value conversion semantics are preserved": "c.getValue()" in module and "Objects.toString(raw).trim()" in module,
    "gateway preserves the users and servers field paths": all(x in module for x in ('getReference(\"users\")', 'child(\"expiry\")', 'child(\"server_id\")', 'child(\"blocked\")', 'getReference(\"servers\")', 'child(\"name\")')),
    "feature owns a versioned Firebase Database dependency": "implementation platform(libs.firebase.bom)" in build and "implementation libs.firebase.database" in build,
    "Home account policy is owned by feature:home": "class HomeAccount191" in policy and "HomePresentation191" not in policy,
    "Home account host is a feature-owned narrow port": "interface HomeAccountHost191" in host and "HomePresentation191" not in host,
    "App feature-host adapter implements the account host port": "HomeAccountHost191" in app_host and "HomeAccount191(featureHost, preferences, accountGateway)" in presentation,
    "Feature account policy consumes the gateway without Firebase references": "accountGateway.load(user)" in policy and "FirebaseDatabase" not in policy,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit("HOME_ACCOUNT_GATEWAY_191_FAIL")
print(f"HOME_ACCOUNT_GATEWAY_191_PASS: {len(checks)} checks")
