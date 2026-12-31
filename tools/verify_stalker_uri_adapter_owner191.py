from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FEATURE = ROOT / "feature/sources/src/main/java/com/rabie/tv2/features/sources/stalker/AndroidStalkerAddress191.kt"
APP_SESSION = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt"
MODULE = ROOT / "feature/sources/build.gradle"
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPortalEndpoint.kt"
DOMAIN_TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/StalkerReconnectEndpointTest.kt"

feature = FEATURE.read_text(encoding="utf-8")
app_session = APP_SESSION.read_text(encoding="utf-8")
module = MODULE.read_text(encoding="utf-8")
domain = DOMAIN.read_text(encoding="utf-8")
domain_test = DOMAIN_TEST.read_text(encoding="utf-8")
checks = {
    "Android Uri adapter is owned by feature:sources and exposes the Domain address contract": "package com.rabie.tv2.features.sources.stalker" in feature and "Uri.parse(input)" in feature and "StalkerPortalEndpoint.Address" in feature,
    "App Stalker session consumes the feature adapter for both portal policies": "::parseStalkerAddress191" in app_session and app_session.count("parseStalkerAddress191") == 2,
    "App host no longer owns Android URI parsing": "import android.net.Uri" not in app_session and "fun parseStalkerAddress191" not in app_session,
    "feature:sources declares Android and Domain dependencies required by the adapter": "id 'com.android.library'" in module and "api project(':domain')" in module,
    "Domain owns reconnect URL normalization and legacy regression coverage": "fun prepare(portalUrl: String" in domain and "fun prepare(url: String, storedMac: String?" in (ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectEndpoint.kt").read_text(encoding="utf-8") and "queryRemovedBeforeParsingEvenWithAdditionalQuestionMarks" in domain_test,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"STALKER_URI_ADAPTER_OWNER_191_PASS: {len(checks)} checks")
