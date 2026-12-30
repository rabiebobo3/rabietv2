#!/usr/bin/env python3
"""Guard Firebase provider and update-result port ownership in feature:login."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/login"
BUILD = ROOT / "feature/login/build.gradle"
provider = MODULE / "LoginAuthProviders191.kt"
factory = MODULE / "LoginUpdateResultFactory191.kt"
notifications = MODULE / "LoginNotifications191.kt"
offline_access = MODULE / "LoginOfflineEntryAccess191.kt"
text = provider.read_text(encoding="utf-8")
factory_text = factory.read_text(encoding="utf-8")
notification_text = notifications.read_text(encoding="utf-8")
offline_access_text = offline_access.read_text(encoding="utf-8")
build = BUILD.read_text(encoding="utf-8")
presentation = (APP / "LoginPresentation191.kt").read_text(encoding="utf-8")
checks = {
    "Firebase database and messaging provider has one feature:login owner": "object LoginAuthProviders191" in text and all(x in text for x in ("FirebaseDatabase", "FirebaseMessaging")) and not (APP / "LoginAuthProviders191.kt").exists(),
    "feature provider owns no Activity or View state": all(x not in text for x in ("Activity", "android.view", "android.widget")),
    "update result factory is a public feature contract": "fun interface LoginUpdateResultFactory191" in factory_text and "internal fun interface" not in factory_text,
    "factory dependencies are declared by feature:login": ("implementation project(':core:lifecycle')" in build or "api project(':core:lifecycle')" in build) and ("implementation libs.firebase.database" in build or "api libs.firebase.database" in build) and "implementation libs.firebase.messaging" in build,
    "App presentation consumes feature provider and factory": all(x in presentation for x in ("LoginAuthProviders191.database()", "LoginUpdateResultFactory191")),
    "notification permission adapter belongs to feature:login": "class LoginNotifications191" in notification_text and not (APP / "LoginNotifications191.kt").exists(),
    "offline-entry port belongs to feature:login and remains public": "fun interface LoginOfflineEntryAccess191" in offline_access_text and not (APP / "LoginOfflineEntryAccess191.kt").exists(),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit("LOGIN_PROVIDERS_OWNER_191_FAIL")
print(f"LOGIN_PROVIDERS_OWNER_191_PASS: {len(checks)} checks")
