#!/usr/bin/env python3
"""Guard Firebase provider and update-result port ownership in feature:login."""
from pathlib import Path
import re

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
presentation = (MODULE / "LoginPresentation191.kt").read_text(encoding="utf-8")
resources = MODULE / "LoginPresentationResources191.kt"
app_host = APP / "LoginPresentationFeatureHost191.kt"
resource_adapter = APP / "LoginPresentationFeatureHost191.kt"
resource_text = resources.read_text(encoding="utf-8")
adapter_text = resource_adapter.read_text(encoding="utf-8")
resource_fields = set(re.findall(r"val\s+(\w+)\s*:\s*Int", resource_text))
resource_mappings = set(re.findall(r"^\s*(\w+)\s*=\s*R\.", adapter_text, re.MULTILINE))
checks = {
    "Firebase database and messaging provider has one feature:login owner": "object LoginAuthProviders191" in text and all(x in text for x in ("FirebaseDatabase", "FirebaseMessaging")) and not (APP / "LoginAuthProviders191.kt").exists(),
    "feature provider owns no Activity or View state": all(x not in text for x in ("Activity", "android.view", "android.widget")),
    "update result factory is a public feature contract": "fun interface LoginUpdateResultFactory191" in factory_text and "internal fun interface" not in factory_text,
    "factory dependencies are declared by feature:login": ("implementation project(':core:lifecycle')" in build or "api project(':core:lifecycle')" in build) and ("implementation libs.firebase.database" in build or "api libs.firebase.database" in build) and "implementation libs.firebase.messaging" in build,
    "Feature-owned presentation consumes Login provider and update factory": all(x in presentation for x in ("LoginAuthProviders191.database()", "LoginAuthProviders191::snapshotText191", "LoginUpdateResultFactory191")) and "com.rabie.tv2.application" not in presentation and "com.rabie.tv2.R" not in presentation and not (APP / "LoginPresentation191.kt").exists(),
    "Login UI consumes a fully mapped typed resource contract": resource_fields == resource_mappings and "uiResources.layout" in presentation and "LoginPresentationResourcesAdapter191.create()" in (APP / "LoginActivity.kt").read_text(encoding="utf-8"),
    "App host alone binds CrashGuard, Home navigation and exit confirmation": all(x in app_host.read_text(encoding="utf-8") for x in ("CrashGuard.install", "HomeActivityEntryPoint191.open(activity)", "ExitConfirm154.show")) and all(x not in presentation for x in ("CrashGuard", "HomeActivityEntryPoint191", "ExitConfirm154")),
    "notification permission adapter belongs to feature:login": "class LoginNotifications191" in notification_text and not (APP / "LoginNotifications191.kt").exists(),
    "offline-entry port belongs to feature:login and remains public": "fun interface LoginOfflineEntryAccess191" in offline_access_text and not (APP / "LoginOfflineEntryAccess191.kt").exists(),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit("LOGIN_PROVIDERS_OWNER_191_FAIL")
print(f"LOGIN_PROVIDERS_OWNER_191_PASS: {len(checks)} checks")
