#!/usr/bin/env python3
"""Integrated architecture contract verifier for RabieTV2 191 (static/source-only)."""
from __future__ import annotations

from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
errors: list[str] = []
checks = 0


def read(rel: str) -> str:
    path = ROOT / rel
    if not path.is_file():
        errors.append(f"missing required file: {rel}")
        return ""
    return path.read_text(encoding="utf-8", errors="replace")


def check(condition: bool, label: str) -> None:
    global checks
    checks += 1
    if not condition:
        errors.append(label)


def sources_under(rel: str) -> list[Path]:
    base = ROOT / rel
    return [p for p in base.rglob("*") if p.is_file() and p.suffix in {".kt", ".java"}] if base.exists() else []


# 1) Public build identity is pinned to the production application ID/version.
app_gradle = read("app/build.gradle")
for token in (
    "namespace 'com.rabie.tv2'",
    'applicationId "com.rabie.tv2"',
    "versionCode 191",
    'versionName "10.9-mac148-complete-191"',
    "minSdk 23",
    "targetSdk 34",
):
    check(token in app_gradle, f"build identity/config missing: {token}")
check('applicationId "com.rabie.tv2.compare23"' not in app_gradle,
      "experimental compare23 application ID must not leak into the production build")

firebase_example = read("app/google-services.json.example")
check('"package_name": "com.rabie.tv2"' in firebase_example,
      "Firebase example package must match the production application ID")

# 2) Gradle modules and one-way dependency direction.
settings = read("settings.gradle")
for module in ("':app'", "':core'", "':core:network'", "':core:lifecycle'", "':core:screen-state'", "':data'", "':domain'", "':playback'", "':feature:live'", "':feature:movies'", "':feature:series'", "':feature:home'", "':feature:login'", "':feature:guide'", "':feature:playback'", "':feature:downloads'", "':feature:favorites'", "':feature:search'", "':feature:dlna'"):
    check(module in settings, f"required Gradle module missing: {module}")
screen_state_gradle = read("core/screen-state/build.gradle")
screen_state_sources = [read("core/screen-state/src/main/kotlin/com/rabie/tv2/core/presentation/" + name)
                        for name in ("CatalogueScreenState.kt", "ScreenNavigationState191.kt")]
check(all(source for source in screen_state_sources) and
      all("import android." not in source and "import androidx." not in source and "com.rabie.tv2.features." not in source for source in screen_state_sources) and
      "implementation project(':core:screen-state')" in read("app/build.gradle") and
      "implementation project(':core:screen-state')" in read("feature/catalogue/build.gradle") and
      "android." not in screen_state_gradle and "com.android" not in screen_state_gradle,
      "per-screen mutable presentation state is owned by the Android-free shared screen-state module")
guide_gradle = read("feature/guide/build.gradle")
guide_policy = ROOT / "feature/guide/src/main/kotlin/com/rabie/tv2/features/guide/PrayerPresentationPolicy191.kt"
home_gradle = read("feature/home/build.gradle")
home_widget = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/PremiumMatchRow152.kt"
check("implementation project(':domain')" in guide_gradle and
      "implementation project(':feature:guide')" in app_gradle and guide_policy.is_file() and
      (ROOT / "feature/guide/src/main/java/com/rabie/tv2/features/guide/PrayerManager.kt").is_file(),
      "Guide policy and Android prayer runtime are owned by :feature:guide and composed by App")
check("implementation project(':core')" in home_gradle and home_widget.is_file() and
      "import com.rabie.tv2.core.R" in home_widget.read_text(encoding="utf-8") and
      (ROOT / "core/src/main/res/drawable/premium_tile152.xml").is_file() and
      "com.rabie.tv2.core.R.drawable.premium_tile152" in read("app/src/main/java/com/rabie/tv2/core/common/ui/PremiumDialogBuilder152.kt") and
      not (ROOT / "feature/guide/src/main/java/com/rabie/tv2/features/guide/PremiumMatchRow152.kt").exists() and
      not (ROOT / "feature/guide/src/main/res/drawable/premium_tile152.xml").exists(),
      "Home owns the match-row UI; shared premium tile styling is owned by Core UI")
dlna_media_owner = ROOT / "feature/dlna/src/main/java/com/rabie/tv2/features/dlna/media/DlnaMediaHttp191.kt"
dlna_media_test = ROOT / "tests/unit/features/dlna/java/com/rabie/tv2/features/dlna/media/DlnaMediaHttp191Test.java"
check(dlna_media_owner.is_file() and dlna_media_test.is_file() and
      "implementation project(':data')" not in read("feature/dlna/build.gradle") and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/dlna/media/DlnaMediaHttp191.kt").exists(),
      "DLNA HTTP/redirect implementation and regression suite must be feature-owned")
dlna_movie_root = "feature/dlna/src/main/java/com/rabie/tv2/features/dlna/movie"
dlna_movie_files = ("MovieDlnaRuntime191.kt", "MovieRelay172.java", "MovieRelay174.java", "MovieRelaySession191.java", "MovieXml174.java")
dlna_movie_sources = [ROOT / dlna_movie_root / name for name in dlna_movie_files]
check(all(path.is_file() for path in dlna_movie_sources) and
      (ROOT / "tests/unit/features/dlna/java/com/rabie/tv2/features/dlna/movie/MovieRelayOwnership191Test.java").is_file() and
      "tests/unit/features/dlna/java" in read("feature/dlna/build.gradle") and
      all(not (ROOT / "app/src/main/java/com/rabie/tv2/features/dlna/movie" / name).exists() for name in dlna_movie_files) and
      all("import android." not in path.read_text(encoding="utf-8") and "MainActivity" not in path.read_text(encoding="utf-8") and
          not re.search(r"(?m)^\s*import\s+com\.rabie\.tv2\.(?:application|features\.(?:player|dlna\.live)|playback|presentation)\.", path.read_text(encoding="utf-8")) for path in dlna_movie_sources),
      "DLNA movie runtime, HTTP relays, XML adapter, and ownership tests must be Android-free and feature-owned")
cast_live_owner = ROOT / "feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/live/LiveCast142.kt"
cast_live_test = ROOT / "tests/unit/features/cast/kotlin/com/rabie/tv2/features/cast/live/LiveCast142Test.kt"
check(cast_live_owner.is_file() and cast_live_test.is_file() and
      "tests/unit/features/cast/kotlin" in read("feature/cast/build.gradle") and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/cast/live/LiveCast142.kt").exists(),
      "framework-free live cast URL adapter and regression tests must be owned by Cast feature")
cast_options = ROOT / "feature/cast/src/main/java/com/rabie/tv2/features/cast/service/CastOptionsProvider.kt"
cast_manifest = read("app/src/main/AndroidManifest.xml")
check(cast_options.is_file() and not (ROOT / "app/src/main/java/com/rabie/tv2/features/cast/service/CastOptionsProvider.kt").exists() and
      "import com.rabie.tv2.application." not in cast_options.read_text(encoding="utf-8") and
      "setTargetActivityClassName(\"com.rabie.tv2.features.main.MainActivity\")" in cast_options.read_text(encoding="utf-8") and
      "com.rabie.tv2.features.cast.service.CastOptionsProvider" in cast_manifest and
      "api libs.gms.cast.framework" in read("feature/cast/build.gradle"),
      "Cast SDK OptionsProvider is owned by :feature:cast and retains the manifest/host launch contract")
refresh_snapshot = ROOT / "feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/screen/RefreshView156.kt"
refresh_snapshot_test = ROOT / "tests/unit/features/catalogue/kotlin/com/rabie/tv2/features/catalogue/screen/RefreshView156Test.kt"
server_row = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/servers/ServerItem.kt"
server_row_test = ROOT / "tests/unit/features/sources/kotlin/com/rabie/tv2/features/sources/servers/ServerItemTest.kt"
check(refresh_snapshot.is_file() and refresh_snapshot_test.is_file() and
      server_row.is_file() and server_row_test.is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/RefreshView156.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/ServerItem.kt").exists() and
      "tests/unit/features/catalogue/kotlin" in read("feature/catalogue/build.gradle") and
      "tests/unit/features/sources/kotlin" in read("feature/sources/build.gradle"),
      "pure Catalogue and Sources models and tests must be owned by their feature modules")
refresh_view_state = ROOT / "feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/screen/CatalogueRefreshViewState156.kt"
refresh_view_state_test = ROOT / "tests/unit/features/catalogue/kotlin/com/rabie/tv2/features/catalogue/screen/CatalogueRefreshViewState156Test.kt"
catalogue_session = read("feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/session/CatalogueFeatureSession191.kt")
main_view_bindings = read("app/src/main/java/com/rabie/tv2/presentation/screen/MainViewBindings191.kt")
check(refresh_view_state.is_file() and refresh_view_state_test.is_file() and
      "val refreshView = CatalogueRefreshViewState156()" in catalogue_session and
      "refreshView156" not in main_view_bindings,
      "catalogue refresh viewport snapshot state is screen-owned by feature:catalogue, not generic App view bindings")
refresh_plan = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPlanPolicy191.kt"
refresh_plan_test = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPlanPolicy191Test.kt"
refresh_adapter = read("app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt")
check(refresh_plan.is_file() and refresh_plan_test.is_file() and
      "CatalogueRefreshPlanPolicy191.route(server.id, assigned)" in refresh_adapter and
      "CatalogueRefreshPlanPolicy191.parseAssignedIds(" in refresh_adapter and
      "CatalogueRefreshPlanPolicy191.expectedParts(" in refresh_adapter and
      "tests/unit/domain/kotlin" in read("domain/build.gradle"),
      "catalogue refresh route/provider-lane policy is Domain-owned, tested, and used by the App adapter")
nova_guard_policy = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaPlaybackGuardPolicy191.kt"
nova_guard_test = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaPlaybackGuardPolicy191Test.kt"
nova_guard_adapter = read("app/src/main/java/com/rabie/tv2/features/player/recovery/NovaRecoveryAdapter191.kt")
check(nova_guard_policy.is_file() and nova_guard_test.is_file() and
      all(f"NovaPlaybackGuardPolicy191.{name}(" in nova_guard_adapter for name in (
          "bufferingExpired", "positionStalled", "maySeekBufferedPosition", "shouldRefill")),
      "Nova watchdog timing/refill thresholds are Domain-owned, tested, and used by App")
failover_url_policy = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverTargetUrlPolicy191.kt"
failover_url_test = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/failover/FailoverTargetUrlPolicy191Test.kt"
failover_adapter = read("app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt")
check(failover_url_policy.is_file() and failover_url_test.is_file() and
      "FailoverTargetUrlPolicy191.matchingBackup(target, getServersList())" in failover_adapter,
      "failover target URL restoration is a tested Domain policy invoked by the App host")
playback_catalogue_port = ROOT / "feature/catalogue/src/main/kotlin/com/rabie/tv2/features/player/binding/PlaybackCatalogueAccess191.kt"
check(playback_catalogue_port.is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/player/binding/PlaybackCatalogueAccess191.kt").exists() and
      "interface PlaybackCatalogueAccess191" in playback_catalogue_port.read_text(encoding="utf-8") and
      "android." not in playback_catalogue_port.read_text(encoding="utf-8"),
      "Catalogue module owns the platform-neutral Playback-facing catalogue capability")
sources_gradle = read("feature/sources/build.gradle")
sources_host = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/stalker/Ultimate187Host.kt"
sources_port = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/stalker/PortalScreenPort191.kt"
sources_host_test = ROOT / "tests/unit/features/sources/kotlin/com/rabie/tv2/features/sources/stalker/Ultimate187Host191Test.kt"
sources_main_files = list((ROOT / "feature/sources/src/main").rglob("*.kt")) + list((ROOT / "feature/sources/src/main").rglob("*.java"))
check("com.android.library" in sources_gradle and
      not re.search(r"(?m)^\s*(?:api|implementation)\s+project\(['\"]:data['\"]\)", sources_gradle) and
      all("com.rabie.tv2.data." not in p.read_text(encoding="utf-8") for p in sources_main_files) and
      "api project(':domain')" in sources_gradle and "api libs.androidx.activity" in sources_gradle and "api libs.androidx.appcompat" in sources_gradle and
      (ROOT / "feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/ServerScreenResources191.kt").is_file() and
      (ROOT / "feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt").is_file() and
      "api libs.volley" in sources_gradle and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/ServerScreenResources191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt").exists() and sources_host.is_file() and
      sources_port.is_file() and sources_host_test.is_file() and
      "android." not in sources_host.read_text(encoding="utf-8") and
      "com.rabie.tv2.features.player" not in sources_host.read_text(encoding="utf-8") and
      "com.rabie.tv2.features.login" not in sources_host.read_text(encoding="utf-8") and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/stalker/Ultimate187Host.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/core/common/contracts/PortalScreenPort191.kt").exists(),
      "Sources feature must own the port-driven portal runtime and module tests")
stalker_contract_root = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/binding"
stalker_contract_names = ("StalkerTransportPort191.kt", "StalkerSessionDataPort191.kt", "StalkerCatalogueDataPort191.kt", "StalkerSeriesDataPort191.kt", "StalkerDataPort191.kt", "StalkerPayload191.kt")
xtream_feature_contract_names = ("XtreamCataloguePort191.kt", "XtreamEpisodePort191.kt", "XtreamRequestPort191.kt", "XtreamRequestResources191.kt", "XtreamDataPort191.kt", "SourceCatalogueAccess191.kt")
check(all((stalker_contract_root / name).is_file() for name in stalker_contract_names + xtream_feature_contract_names) and
      all(not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding" / name).exists() for name in stalker_contract_names + xtream_feature_contract_names) and
      all("com.android.volley" not in (stalker_contract_root / name).read_text(encoding="utf-8") and "org.json" not in (stalker_contract_root / name).read_text(encoding="utf-8") for name in stalker_contract_names + xtream_feature_contract_names),
      "Stalker/independent Xtream workflow contracts are owned by :feature:sources, not App")
guide_policy = ROOT / "feature/guide/src/main/kotlin/com/rabie/tv2/features/guide/PrayerPresentationPolicy191.kt"
guide_policy_test = ROOT / "tests/unit/features/guide/kotlin/com/rabie/tv2/features/guide/PrayerPresentationPolicy191Test.kt"
guide_prayer_manager = ROOT / "feature/guide/src/main/java/com/rabie/tv2/features/guide/PrayerManager.kt"
check(guide_policy.is_file() and guide_policy_test.is_file() and guide_prayer_manager.is_file() and
      "tests/unit/features/guide/kotlin" in guide_gradle and
      "implementation project(':core')" in guide_gradle and "implementation project(':domain')" in guide_gradle and
      "PrayerPresentationPolicy191.weatherDescription(code)" in guide_prayer_manager.read_text(encoding="utf-8") and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/guide/PrayerManager.kt").exists() and
      "android." not in guide_policy.read_text(encoding="utf-8") and "java.net." not in guide_policy.read_text(encoding="utf-8"),
      "Guide feature module owns its Android prayer adapter, Domain/Core dependencies, and pure tested presentation policy")
home_owner = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomePreferences191.kt"
login_owner = ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginPreferences191.kt"
check("implementation project(':feature:home')" in app_gradle and
      "implementation project(':core')" in read("feature/home/build.gradle") and
      "implementation project(':domain')" in read("feature/home/build.gradle") and
      "implementation libs.firebase.database" in read("feature/home/build.gradle") and
      "tests/unit/features/home/kotlin" in read("feature/home/build.gradle") and home_owner.is_file() and
      (ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeAccountGateway191.kt").is_file() and
      (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/features/home/HomePreferences191Test.kt").is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePreferences191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomeAccountGateway191.kt").exists(),
      "Home preferences, Firebase account gateway, and account snapshot must be feature-owned in :feature:home")
check("implementation project(':feature:login')" in app_gradle and
      "tests/unit/features/login/kotlin" in read("feature/login/build.gradle") and login_owner.is_file() and
      (ROOT / "tests/unit/features/login/kotlin/com/rabie/tv2/features/login/LoginPreferences191Test.kt").is_file() and
      (ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginAuthController191.kt").is_file() and
      (ROOT / "tests/unit/features/login/kotlin/com/rabie/tv2/features/login/LoginAuthController191Test.kt").is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginPreferences191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginAuthController191.kt").exists(),
      "Login preferences and authentication workflow/tests must be owned by :feature:login")
favorite_port = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/favorites/PersonalLibraryPersistence191.kt"
favorite_facade = ROOT / "feature/favorites/src/main/java/com/rabie/tv2/features/favorites/storage/PersonalLibraryPreferences191.kt"
favorite_store = ROOT / "data/src/main/java/com/rabie/tv2/data/repositories/favorites/SharedPreferencesPersonalLibraryStore191.kt"
favorite_access = ROOT / "feature/favorites/src/main/java/com/rabie/tv2/features/favorites/storage/PersonalLibraryAccess191.kt"
check(favorite_port.is_file() and favorite_facade.is_file() and favorite_store.is_file() and favorite_access.is_file() and
      "implementation project(':feature:favorites')" in app_gradle and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/main/binding/MainPersonalLibraryAccess191.kt").exists() and
      "api project(':domain')" in read("feature/favorites/build.gradle") and
      "testImplementation project(':data')" in read("feature/favorites/build.gradle") and
      not re.search(r"(?m)^\s*implementation\s+project\(':data'\)", read("feature/favorites/build.gradle")) and
      "implementation project(':domain')" in read("data/build.gradle") and
      not (ROOT / "feature/favorites/src/main/java/com/rabie/tv2/features/favorites/storage/SharedPreferencesPersonalLibraryStore191.kt").exists() and
      "android." not in favorite_port.read_text(encoding="utf-8") and
      "SharedPreferences" not in favorite_facade.read_text(encoding="utf-8") and
      "com.google.gson" not in favorite_facade.read_text(encoding="utf-8"),
      "Favorites persistence must flow through a Domain port to Data; Feature facade stays platform/serialization-free")
home_port = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeBackgroundAccess191.kt"
login_auth_port = ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginAuthUi191.kt"
check(home_port.is_file() and login_auth_port.is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomeBackgroundAccess191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginAuthUi191.kt").exists() and
      "interface HomeBackgroundAccess191" in home_port.read_text(encoding="utf-8") and
      "interface LoginAuthUi191" in login_auth_port.read_text(encoding="utf-8") and
      "android." not in login_auth_port.read_text(encoding="utf-8") and
      "Firebase" not in login_auth_port.read_text(encoding="utf-8"),
      "Home and Login UI ports must be feature-owned and framework-neutral")
home_update_state = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeUpdateState191.kt"
login_update_state = ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginUpdateState191.kt"
login_update_binding = ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginUpdateBinding191.kt"
check(home_update_state.is_file() and login_update_state.is_file() and login_update_binding.is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/updates/UpdateBindings191.kt").exists() and
      (ROOT / "tests/unit/features/home/kotlin/com/rabie/tv2/features/home/HomeUpdateState191Test.kt").is_file() and
      (ROOT / "tests/unit/features/login/kotlin/com/rabie/tv2/features/login/LoginUpdateState191Test.kt").is_file() and
      "feature:updates" not in read("settings.gradle") and "feature:updates" not in app_gradle and
      not (ROOT / "feature/updates").exists(),
      "Home and Login update state belong to their owning features; no empty Updates module remains")
check("implementation project(':domain')" in read("data/build.gradle") and
      "implementation project(':core:network')" in read("data/build.gradle"),
      "Data must depend inward on Domain and the shared Core Network policy")
check("implementation project(':core:lifecycle')" in app_gradle and
      (ROOT / "core/lifecycle/src/main/java/com/rabie/tv2/core/lifecycle/AndroidScreenHostContracts191.kt").is_file(),
      "Android lifecycle host contracts must be owned by Core Lifecycle")
check((ROOT / "core/network/src/main/kotlin/com/rabie/tv2/core/network/NetworkTimeoutPolicy191.kt").is_file() and
      "NetworkTimeouts191.normalize" in (ROOT / "data/src/main/java/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191.kt").read_text(encoding="utf-8"),
      "shared network timeout policy must be implemented by Core Network and used by Data")
dlna_gradle = read("feature/dlna/build.gradle")
check("api project(':core')" in dlna_gradle and "api project(':domain')" in dlna_gradle and
      "tests/unit/features/dlna/java" in dlna_gradle and "tests/unit/features/dlna/kotlin" in dlna_gradle,
      "DLNA runtime and its protocol regressions must be owned by the DLNA module")
check((ROOT / "feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaControlTransport191.java").is_file() and
      (ROOT / "feature/dlna/src/main/java/com/rabie/tv2/features/dlna/discovery/DlnaDiscovery191.kt").is_file() and
      (ROOT / "tests/unit/features/dlna/kotlin/com/rabie/tv2/DlnaFeatureSession191Test.kt").is_file(),
      "DLNA control/discovery/session implementation and tests must have the same Gradle owner")
dlna_sources = sources_under("feature/dlna/src/main")
check(bool(dlna_sources) and all("com.rabie.tv2.features.main" not in p.read_text(encoding="utf-8", errors="replace") and
                                 "com.rabie.tv2.features.sources" not in p.read_text(encoding="utf-8", errors="replace")
                                 for p in dlna_sources),
      "DLNA module must remain independent from App screens and provider adapters")
check("implementation project(':core')" in app_gradle and
      "../core/src/main/java" not in app_gradle,
      "Core production code must be built by its own module and composed by App")
check("../tests/unit/core/java" in read("core/build.gradle"),
      "Core unit tests must be executed by the Core module")
playback_gradle = read("playback/build.gradle")
check("project(':playback')" in app_gradle and
      "../app/src/main/java/com/rabie/tv2/features/player/engine" not in app_gradle and
      "../playback/src/main/java" not in app_gradle and
      "src/main/java" in playback_gradle and
      "../tests/unit/playback/kotlin" in playback_gradle,
      "Playback adapters must compile in App while reusable Playback source/tests are owned by Playback")
for test in ("MainRecoverySession191Test.kt", "PlaybackResources191Test.kt"):
    check((ROOT / f"tests/unit/playback/kotlin/com/rabie/tv2/{test}").is_file(),
          f"Playback module regression test missing: {test}")
check((ROOT / "feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt").is_file() and
      "../tests/unit/features/playback/kotlin" in read("feature/playback/build.gradle") and
      (ROOT / "tests/unit/features/playback/kotlin/com/rabie/tv2/PlaybackFeatureSession191Test.kt").is_file() and
      "implementation project(':feature:playback')" in app_gradle,
      "Player feature implementation and session tests must be owned by :feature:playback")
history_session = ROOT / "feature/history/src/main/kotlin/com/rabie/tv2/features/history/session/WatchHistoryFeatureSession191.kt"
history_test = ROOT / "tests/unit/features/history/kotlin/com/rabie/tv2/features/history/session/WatchHistoryFeatureSession191Test.kt"
check(history_session.is_file() and history_test.is_file() and
      "tests/unit/features/history/kotlin" in read("feature/history/build.gradle") and
      "implementation project(':feature:history')" in app_gradle and
      "WatchHistoryFeatureSession191" in read("app/src/main/java/com/rabie/tv2/di/composition/main/MainFeatureSessions191.kt") and
      "historyOwner = watchHistory.domainOwner" in read("app/src/main/java/com/rabie/tv2/di/composition/main/MainFeatureSessions191.kt") and
      "historyOwner = historyOwner" in read("feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/session/CatalogueFeatureSession191.kt"),
      "History feature session must own app-scoped state and share its Domain policy instance through the compatibility aggregate")
playback_boundaries = read("gradle/architecture-boundaries.gradle")
check("tests/unit/features/playback/kotlin/com/rabie/tv2/PlaybackFeatureSession191Test.kt" in playback_boundaries,
      "Gradle architecture guard must track the relocated Player feature regression test")
playback_test_sources = sorted((ROOT / "tests/unit/playback").rglob("*.kt"))
check(all("import com.rabie.tv2.features." not in path.read_text(encoding="utf-8") for path in playback_test_sources),
      "Playback module tests must not rely on app-host feature classes")
check((ROOT / "tests/unit/core/java/com/rabie/tv2/DiagTest.java").is_file() and
      (ROOT / "tests/unit/core/java/com/rabie/tv2/core/common/diagnostics/DiagPrivacyTest.java").is_file(),
      "Core unit regression tests must live under tests/unit/core")
check("implementation project(':data')" in app_gradle and "implementation project(':domain')" in app_gradle,
      "App must compose Data and Domain")
core_gradle = read("core/build.gradle")
check("project(':domain')" in core_gradle and "project(':data')" not in core_gradle and
      "../core/src/main/java" not in app_gradle and
      (ROOT / "core/src/main/java/com/rabie/tv2/core/settings/SettingsFeatureAccess191.kt").is_file() and
      "feature:settings" not in read("settings.gradle"),
      "Core is a separate module for shared capabilities, depends inward on Domain, and no standalone Settings module remains")
for source in sources_under("core/src/main"):
    text = source.read_text(encoding="utf-8", errors="replace")
    if re.search(r"(?m)^\s*import\s+com\.rabie\.tv2\.(?:application|data|features|portal)\.", text):
        errors.append(f"Core has an outer-layer dependency: {source.relative_to(ROOT)}")
check("implementation project(':app')" not in read("data/build.gradle"),
      "Data must never depend on App")
for module in ("live", "movies", "series", "playback", "history", "downloads", "favorites", "search"):
    feature_gradle = read(f"feature/{module}/build.gradle")
    check("project(':domain')" in feature_gradle,
          f"{module} feature module must depend on Domain")
    check(f"implementation project(':feature:{module}')" in app_gradle,
          f"App must compose the {module} feature module")
check(all(not re.search(r"project\(['\"]:feature:", p.read_text(encoding="utf-8"))
          for p in (ROOT / "feature").glob("*/build.gradle")),
      "Feature Gradle modules must not depend on sibling feature modules")

# Cross-screen navigation is routed through App composition, not feature-to-feature imports.
main_navigation = read("app/src/main/java/com/rabie/tv2/features/main/navigation/MainNavigation.kt")
catalogue_lookup = read("domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueLookupPolicy191.kt")
check("fun <T : ChannelRecord> hasChildren(" in catalogue_lookup and
      "fun <T : ChannelRecord> findById(" in catalogue_lookup and
      "fun findCategoryId(" in catalogue_lookup and
      "CatalogueLookupPolicy191.hasChildren(id)" in main_navigation and
      "CatalogueLookupPolicy191.findById(id, catalogueStore191.database)" in main_navigation and
      "CatalogueLookupPolicy191.findCategoryId(categories, categoryName)" in main_navigation,
      "framework-free catalogue lookup rules are owned by Domain and App supplies only current-state snapshots")
main_settings = read("app/src/main/java/com/rabie/tv2/features/main/ui/MainSettingsDialogEvents191.kt")
login_presentation = read("feature/login/src/main/java/com/rabie/tv2/features/login/LoginPresentation191.kt")
login_presentation_host = read("app/src/main/java/com/rabie/tv2/features/login/LoginPresentationFeatureHost191.kt")
login_auth_controller = read("feature/login/src/main/java/com/rabie/tv2/features/login/LoginAuthController191.kt")
login_activity = read("app/src/main/java/com/rabie/tv2/features/login/LoginActivity.kt")
home_entrypoint = read("app/src/main/java/com/rabie/tv2/application/composition/home/HomeActivityEntryPoint191.kt")
check("HomeActivityEntryPoint191.open(this, reuseExisting = true)" in main_navigation and
      "HomeActivityEntryPoint191.open(this, openRowsPicker = true, reuseExisting = true)" in main_settings and
      "homeNavigation.openHome()" in login_presentation and "HomeActivityEntryPoint191.open(activity)" in login_presentation_host and
      all("import com.rabie.tv2.features.home.HomeActivity" not in source
          for source in (main_navigation, main_settings, login_presentation)) and
      "if (reuseExisting)" in home_entrypoint and
      "Intent.FLAG_ACTIVITY_REORDER_TO_FRONT" in home_entrypoint and
      'intent.putExtra("open_rows_picker", true)' in home_entrypoint,
      "Cross-screen navigation to Home must pass through App composition and preserve each launch mode/row-picker contract")
login_composition = read("app/src/main/java/com/rabie/tv2/application/composition/login/LoginScreenComposition191.kt")
check("LoginOfflineEntryAccess191" in login_presentation and
      "OfflineDownloads148" not in login_presentation and "OfflineDownloads148" not in login_activity and
      "LoginScreenComposition191.offlineEntryAccess(this)" in login_activity and
      "OfflineDownloads148.installEntry(entry)" in login_composition and "OfflineLibraryActivity148::class.java" in login_composition and
      "LoginUpdateBinding191" not in login_presentation and "features.updates" not in login_presentation and
      "LoginUpdateResultFactory191" in login_presentation and
      "LoginUpdateBinding191" in login_composition and
      "features.updates" not in login_auth_controller and
      "domain.workflow.Continuation191" in login_auth_controller and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginAuthController191.kt").exists() and
      "implementation project(':domain')" in read("feature/login/build.gradle") and
      "implementation project(':core')" in read("feature/login/build.gradle") and
      "implementation libs.firebase.messaging" in read("feature/login/build.gradle") and
      "authState191.configure(prefs, LoginAuthProviders191.database(), LoginAuthProviders191::snapshotText191)" in login_presentation and
      "authState191.database()" in login_presentation and
      (ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginAuthProviders191.kt").is_file() and
      (ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginNotifications191.kt").is_file() and
      (ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginOfflineEntryAccess191.kt").is_file() and
      (ROOT / "feature/login/src/main/java/com/rabie/tv2/features/login/LoginUpdateResultFactory191.kt").is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginAuthProviders191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginNotifications191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginOfflineEntryAccess191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/login/LoginUpdateResultFactory191.kt").exists(),
      "Login auth orchestration, Firebase provider and notification adapter are feature-owned; App composes Home, Downloads and Updates ports")
main_settings_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainSettingsDialogEvents191Scope191.kt")
main_dialogs_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainDialogsScope191.kt")
main_adapter_ui = read("app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt")
main_adapter_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainAdapterEvents191Scope191.kt")
main_heartbeat_player = read("app/src/main/java/com/rabie/tv2/features/player/watchdog/MainHeartbeat191.kt")
main_heartbeat_scope = read("app/src/main/java/com/rabie/tv2/features/player/binding/MainHeartbeat191Scope191.kt")
main_playback_composition = read("app/src/main/java/com/rabie/tv2/di/composition/main/MainPlaybackRecoveryBindings191.kt")
main_ui_composition = read("app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenUiPresentationGraph191.kt")
guide_prayer_manager = read("feature/guide/src/main/java/com/rabie/tv2/features/guide/PrayerManager.kt")
main_utils = read("app/src/main/java/com/rabie/tv2/features/main/util/MainUtils.kt")
main_bootstrap = read("app/src/main/java/com/rabie/tv2/features/main/runtime/MainBootstrap191.kt")
main_input = read("app/src/main/java/com/rabie/tv2/features/main/runtime/MainInput191.kt")
main_bootstrap_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainBootstrap191Scope191.kt")
main_input_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainInput191Scope191.kt")
main_remote_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainRemote191Scope191.kt")
main_navigation_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainNavigationScope191.kt")
main_lifecycle_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainLifecycle191Scope191.kt")
main_lifecycle_runtime = read("app/src/main/java/com/rabie/tv2/features/main/runtime/MainLifecycle191.kt")
main_settings_scope = read("app/src/main/java/com/rabie/tv2/features/main/binding/MainSettingsDialogEvents191Scope191.kt")
source_stalker_scope = read("app/src/main/java/com/rabie/tv2/features/sources/binding/MainStalkerSessionScope191.kt")
cast_session_access = ROOT / "feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/session/CastSessionAccess191.kt"
check("CastSessionAccess191" in main_lifecycle_scope and "MainCastSessionAccess191" not in main_lifecycle_scope and
      cast_session_access.is_file() and "CastSessionOwner191" not in main_lifecycle_scope and
      "castProxyActive()" in main_lifecycle_runtime and "CastProxyService143" not in main_lifecycle_runtime and
      "provide_isCasting191" in main_settings_scope and "CastSessionOwner191" not in main_settings_scope,
      "Cast owns its public host lifecycle capability; Main consumes the narrow adapter, not Cast implementations")
check("com.rabie.tv2.domain.sources.StalkerScreenState191" in source_stalker_scope and
      "features.catalogue.presentation.StalkerScreenState191" not in source_stalker_scope and
      (ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerCategoryPages.kt").is_file(),
      "Stalker page/session state is source-domain owned, not owned by Catalogue presentation")
check("LoginContinuation191" not in login_presentation and "MainActivity" not in main_utils,
      "Login and Main utilities must not retain stale cross-screen/update imports")
check("com.rabie.tv2.features.search." not in main_bootstrap and
      "com.rabie.tv2.features.search." not in main_input and
      "fun setupSearch(): kotlin.Unit" in main_bootstrap_scope and
      "fun startVoiceSearch(): kotlin.Unit" in main_input_scope,
      "Main bootstrap/input call Search through binding actions rather than Search extensions")
check("features.favorites.loadFavs" not in main_bootstrap and
      "features.favorites.loadWatchHistory" not in main_bootstrap and
      "features.favorites.loadFavs" not in main_bootstrap_scope and
      "features.favorites.loadWatchHistory" not in main_bootstrap_scope and
      "fun loadFavs(): kotlin.Unit" in main_bootstrap_scope and
      "fun loadWatchHistory(): kotlin.Unit" in main_bootstrap_scope,
      "Main bootstrap routes Favorites/History through existing composition actions")
check("features.main.ui.showSettingsMenu" not in main_input_scope and
      all(symbol not in main_remote_scope for symbol in (
          "features.catalogue.screen.saveCustomOrder", "features.catalogue.screen.saveGroupOrder",
          "features.main.navigation.moveListFocus", "features.main.ui.MainUi.hideSidePanelFull",
          "features.main.ui.MainUi.showSidePanelFull", "features.main.ui.showSettingsMenu",
          "features.main.ui.toggleFull", "features.player.player.MainPlayer.seek",
          "features.player.player.MainPlayer.showOverlay", "features.player.player.MainPlayer.togglePlay")) and
      "features.player.player.MainPlayer.showOverlay" not in main_navigation_scope and
      all(f"fun {name}" in main_remote_scope for name in ("saveCustomOrder", "saveGroupOrder", "seek", "showOverlay", "showSettingsMenu", "showSidePanelFull", "togglePlay")),
      "Main Remote and Input scopes expose typed actions instead of importing duplicate feature extensions")
check("checkPrayer() = screen.checkPrayer191()" in main_heartbeat_player and
      "PrayerManager" not in main_heartbeat_player and
      "fun checkPrayer191(): kotlin.Unit" in main_heartbeat_scope and
      "PrayerManager.checkAndTrigger(host.context)" in main_playback_composition,
      "Player heartbeat requests Guide prayer checks through a binding action implemented by App composition")
check(not any(token in main_settings for token in (
          "com.rabie.tv2.features.cast.", "com.rabie.tv2.features.downloads.", "com.rabie.tv2.features.sources.")) and
      "com.rabie.tv2.features.player." not in guide_prayer_manager and
      "com.rabie.tv2.playback.session." not in guide_prayer_manager,
      "Main settings and Guide prayer manager must not retain stale sibling-feature imports")
check("openOfflineLibrary148()" in main_settings and
      "OfflineLibraryActivity148" not in main_settings and
      "fun openOfflineLibrary148()" in main_settings_scope and
      "override fun openOfflineLibrary148()" in main_ui_composition and
      "features.downloads.ui.OfflineLibraryActivity148" in main_ui_composition and
      "screen.kidsModePin191()" in main_settings and
      "screen.setKidsMode191(enable)" in main_settings and
      "KidsModeDefaults191" not in main_settings and
      "SettingsFeatureAccess191" not in main_settings and
      all("com.rabie.tv2.features.downloads." not in source
          for source in (main_settings, main_settings_scope, main_adapter_ui, main_adapter_scope)) and
      "com.rabie.tv2.features.cast.ui.*" not in main_settings_scope and
      "com.rabie.tv2.features.sources.m3u.*" not in main_settings_scope and
      "override fun kidsModePin191()" in main_ui_composition and
      "override fun setKidsMode191(enable: kotlin.Boolean)" in main_ui_composition and
      "PersonalLibraryAccess191" in main_dialogs_scope and
      "com.rabie.tv2.features.favorites.storage.PersonalLibraryAccess191" in main_dialogs_scope and
      "PersonalLibraryPreferences191" not in main_dialogs_scope and
      "PersonalLibraryAccess191" in read("app/src/main/java/com/rabie/tv2/di/composition/main/PersonalLibraryComposition191.kt"),
      "Main uses the Favorites-owned persistence contract; App composition owns the Data-backed implementation")

# Binding scopes should depend only on symbols they actually expose or use.
stale_scope_imports: list[str] = []
app_features_root = ROOT / "app/src/main/java/com/rabie/tv2/features"
for scope in sources_under("app/src/main/java/com/rabie/tv2/features"):
    if not scope.name.endswith("Scope191.kt"):
        continue
    original = scope.read_text(encoding="utf-8", errors="replace")
    code = "\n".join(line for line in original.splitlines() if not re.match(r"\s*import\s", line))
    for match in re.finditer(r"(?m)^\s*import\s+com\.rabie\.tv2\.features\.([\w.]+)\.\*\s*$", original):
        package_dir = app_features_root / match.group(1).replace(".", "/")
        declarations: set[str] = set()
        if package_dir.is_dir():
            for declaration_file in package_dir.rglob("*"):
                if declaration_file.suffix not in {".kt", ".java"}:
                    continue
                declaration_text = declaration_file.read_text(encoding="utf-8", errors="replace")
                declarations.update(re.findall(r"\b(?:fun|class|object|interface|enum\s+class|typealias|val|var)\s+([A-Za-z_]\w*)", declaration_text))
        if declarations and not any(re.search(r"\b" + re.escape(name) + r"\b", code) for name in declarations):
            stale_scope_imports.append(f"{scope.relative_to(ROOT)}: {match.group(0).strip()}")
check(not stale_scope_imports,
      "binding scopes must not keep wildcard feature imports with no referenced package symbols: " + "; ".join(stale_scope_imports[:3]))

# 3) Domain remains framework/provider/UI independent.
domain_sources = sources_under("domain/src/main")
check(bool(domain_sources), "Domain production source set must not be empty")
forbidden_domain = re.compile(
    r"(?m)^\s*import\s+(?:android(?:x)?\.|com\.google\.firebase\.|"
    r"com\.google\.android\.gms\.|com\.android\.volley\.|"
    r"com\.google\.gson\.|com\.rabie\.tv2\.(?:data|portal|features|application|presentation)\.)"
)
for source in domain_sources:
    text = source.read_text(encoding="utf-8", errors="replace")
    if forbidden_domain.search(text):
        errors.append(f"Domain has a forbidden framework/outer-layer import: {source.relative_to(ROOT)}")

# Framework-free feature policies and their regression tests move with their real Domain owner.
domain_feature_owners = (
    "domain/src/main/java/com/rabie/tv2/domain/guide/MatchPolicy153.java",
    "domain/src/main/java/com/rabie/tv2/domain/catalogue/CatalogueSession158.java",
    "domain/src/main/kotlin/com/rabie/tv2/domain/sources/CloudServerCsvParser191.kt",
    "domain/src/main/kotlin/com/rabie/tv2/domain/cast/CastProxySessionOwner191.kt",
)
for path in domain_feature_owners:
    check((ROOT / path).is_file(), f"Domain-owned feature policy missing: {path}")
for path in (
    "tests/unit/domain/java/com/rabie/tv2/domain/guide/MatchPolicy153Test.java",
    "tests/unit/domain/java/com/rabie/tv2/domain/catalogue/CatalogueSession158Test.java",
    "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/CloudServerCsvParser191Test.kt",
    "tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/CastProxySessionOwner191Test.kt",
):
    check((ROOT / path).is_file(), f"Domain policy regression test missing from its owner: {path}")
for path in (
    "feature/src/main/java/com/rabie/tv2/features/guide/MatchPolicy153.java",
    "feature/src/main/java/com/rabie/tv2/features/catalogue/store/CatalogueSession158.java",
    "feature/src/main/java/com/rabie/tv2/features/sources/servers/CloudServerCsvParser191.kt",
    "feature/src/main/java/com/rabie/tv2/features/cast/service/CastProxySessionOwner191.kt",
):
    check(not (ROOT / path).exists(), f"Duplicate Domain policy remains in shared feature source: {path}")

domain_java_root = ROOT / "domain/src/main/java"
domain_kotlin_root = ROOT / "domain/src/main/kotlin"
check(not list(domain_java_root.rglob("*.kt")) and not list(domain_kotlin_root.rglob("*.java")),
      "Domain Java and Kotlin implementations must live under their matching source roots")

# Android minSdk is 23; java.util.function is not available until API 24 without core-library desugaring.
all_production_sources = [
    p for root in ("app/src/main", "core/src/main", "core/network/src/main", "core/lifecycle/src/main", "core/screen-state/src/main", "data/src/main", "domain/src/main", "feature/src/main", "feature/cast/src/main", "feature/catalogue/src/main", "feature/sources/src/main", "feature/home/src/main", "feature/login/src/main", "feature/guide/src/main", "feature/playback/src/main", "feature/history/src/main", "feature/favorites/src/main", "feature/dlna/src/main", "playback/src/main")
    for p in sources_under(root)
]
for source in all_production_sources:
    if re.search(r"(?m)^\s*import\s+java\.util\.function\.", source.read_text(encoding="utf-8", errors="replace")):
        errors.append(f"API-24 java.util.function import in minSdk-23 production source: {source.relative_to(ROOT)}")

# 4) Data may adapt platforms and providers, but cannot import App/features/UI/player/firebase.
data_sources = sources_under("data/src/main")
check(bool(data_sources), "Data production source set must not be empty")
forbidden_data = re.compile(
    r"(?m)^\s*import\s+(?:com\.rabie\.tv2\.(?:features|application|presentation)\.|"
    r"com\.rabie\.tv2\.core\.(?!network\.)|com\.google\.firebase\.|com\.google\.android\.gms\.|"
    r"androidx\.(?:appcompat|fragment|lifecycle|media3|activity)\.)"
)
for source in data_sources:
    text = source.read_text(encoding="utf-8", errors="replace")
    if forbidden_data.search(text):
        errors.append(f"Data imports App/UI/backend/player implementation: {source.relative_to(ROOT)}")

check((ROOT / "data/src/main/java/com/rabie/tv2/data/repositories/catalogue/CatalogueStore145.java").is_file(),
      "streaming catalogue persistence implementation must be Data-owned")
check(not (ROOT / "feature/src/main/java/com/rabie/tv2/features/catalogue/store/CatalogueStore145.java").exists(),
      "duplicate catalogue persistence must not remain in shared feature sources")
check((ROOT / "tests/unit/data/java/com/rabie/tv2/data/repositories/catalogue/CatalogueStore145Test.java").is_file() and
      "../tests/unit/data/java" in read("data/build.gradle"),
      "catalogue persistence regressions must run in the Data module")

# Test sources follow their production owner; app must not recompile domain/data/core unit suites.
core_gradle = read("core/build.gradle")
data_gradle = read("data/build.gradle")
check("../tests/unit/core/kotlin" in core_gradle and
      (ROOT / "tests/unit/core/kotlin/com/rabie/tv2/CoalescingTaskTest.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/CoalescingTaskTest.kt").exists(),
      "Core Kotlin tests must compile and run only from the Core owner")
check("../tests/unit/data/kotlin" in data_gradle and
      (ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191Test.kt").is_file() and
      (ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/sources/CatalogueJson135Test.kt").is_file() and
      (ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/sources/stalker/StalkerLiveValidityTest.kt").is_file() and
      (ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/repositories/CrossSourceSearch191Test.kt").is_file() and
      (ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/database/WatchHistoryDatabase191Test.kt").is_file() and
      (ROOT / "data/src/main/java/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191.kt").is_file() and
      (ROOT / "data/src/main/java/com/rabie/tv2/data/sources/CatalogueJson135.kt").is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/HttpServerReachabilityProbe191.kt").exists() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/sources/xtream/CatalogueJson135.kt").exists() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/features/sources/servers/HttpServerReachabilityProbe191Test.kt").exists() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/CatalogueJson135Test.kt").exists(),
      "Data network/parser implementations and regression tests must be Data-owned, not App tests")
check("testImplementation libs.json" in data_gradle and
      "testImplementation libs.mockwebserver" in data_gradle and
      "testImplementation libs.robolectric" in data_gradle and
      "maxHeapSize = '384m'" in data_gradle,
      "Data tests require JSON, local HTTP, Robolectric and streaming stress-test dependencies")
check("../tests/unit/core/kotlin" in core_gradle and
      "testImplementation libs.robolectric" in core_gradle and
      (ROOT / "tests/unit/core/kotlin/com/rabie/tv2/MainUiTasks191AndroidTest.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/MainUiTasks191AndroidTest.kt").exists(),
      "Core Android lifecycle regression tests must run under the Core owner")
catalog = read("gradle/libs.versions.toml")
check("media3 = \"1.2.1\"" in catalog and "junit = \"4.13.2\"" in catalog and
      "implementation libs.media3.exoplayer" in app_gradle and
      "platform(libs.firebase.bom)" in app_gradle and
      not re.search(r"['\"][A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[0-9][^'\"]*['\"]", "\n".join(p.read_text(encoding="utf-8", errors="replace") for p in ROOT.glob("**/build.gradle"))),
      "External dependency versions must be centralized in the Gradle version catalog")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/ForcedSessionRecoveryTest.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/ForcedSessionRecoveryTest.kt").exists(),
      "Domain session-recovery regression tests must run under the Domain owner")
for test in (
    "ChannelNameCleaner191Test.kt", "CatalogueSafety136Test.kt", "CatalogueSessionCoordinatorTest.kt",
    "FailoverRetryGateTest.kt", "StalkerContentValidityTest.kt", "StalkerPortalEndpointTest.kt",
    "StalkerReconnectEndpointTest.kt", "StalkerReconnectTopUpTest.kt", "XtreamApiAddressTest.kt",
):
    check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2" / test).is_file() and
          not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2" / test).exists(),
          f"Domain regression test must have a single Domain owner: {test}")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelGroupPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelGroupPolicy191Test.kt").exists(),
      "Catalogue side-panel group policy regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelProjection191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelProjection191Test.kt").exists(),
      "Catalogue side-panel projection regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSideEpisodePolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSideEpisodePolicy191Test.kt").exists(),
      "Catalogue side-episode policy regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentSafetyPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentSafetyPolicy191Test.kt").exists(),
      "Catalogue content-safety regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/playback/LiveStreamFormatPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/playback/LiveStreamFormatPolicy191Test.kt").exists(),
      "Live stream format regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodePlaybackRoutePolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodePlaybackRoutePolicy191Test.kt").exists(),
      "Stalker episode playback route regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverSelectionPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverSelectionPolicy191Test.kt").exists(),
      "Assigned failover active-selection regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverServerPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverServerPolicy191Test.kt").exists(),
      "Assigned failover server-order regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/InlinePanelServerPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/sources/InlinePanelServerPolicy191Test.kt").exists(),
      "Inline panel server regression test must have a single Domain owner")
check((ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaSourceQueryPolicy191Test.kt").is_file() and
      not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/domain/recovery/NovaSourceQueryPolicy191Test.kt").exists(),
      "Nova source-query regression test must have a single Domain owner")
for test in (
    "StalkerCategoryValidityTest.kt", "XtreamApiClientTest.kt", "XtreamApiValidityTest.kt",
    "XtreamSource191Test.kt", "StalkerSelectedLiveLinkTest.kt", "ProductionOrderCodecTest.kt",
):
    check((ROOT / "tests/unit/data/kotlin/com/rabie/tv2" / test).is_file() and
          not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2" / test).exists(),
          f"Data regression test must have a single Data owner: {test}")
for test in (
    "ScreenBootstrap191Test.kt", "ScreenLifecycle191Test.kt", "ScreenRemote191Test.kt",
    "ChannelKind191Test.kt", "FailoverActivationCoordinatorTest.kt", "FailoverTargetSelectorTest.kt",
):
    check(not (ROOT / "tests/unit/app/kotlin/com/rabie/tv2" / test).exists(),
          f"duplicate App copy of owner regression test must be removed: {test}")

# 4b) Data implementations may be referenced only by explicit App composition adapters.
composition_roots = (
    ROOT / "app/src/main/java/com/rabie/tv2/di/composition",
    ROOT / "app/src/main/java/com/rabie/tv2/application/composition",
)
app_adapter_allowlist: set[str] = set()
actual_data_references: set[str] = set()
source_roots = ("app/src/main/java/com/rabie/tv2", "core/src/main/java/com/rabie/tv2", "core/network/src/main/kotlin/com/rabie/tv2", "core/lifecycle/src/main/java/com/rabie/tv2", "core/screen-state/src/main/kotlin/com/rabie/tv2", "feature/cast/src/main/kotlin/com/rabie/tv2", "feature/catalogue/src/main/kotlin/com/rabie/tv2", "feature/sources/src/main/kotlin/com/rabie/tv2", "feature/guide/src/main/java/com/rabie/tv2", "feature/guide/src/main/kotlin/com/rabie/tv2", "feature/home/src/main/java/com/rabie/tv2", "feature/home/src/main/kotlin/com/rabie/tv2", "feature/login/src/main/java/com/rabie/tv2", "feature/login/src/main/kotlin/com/rabie/tv2", "feature/playback/src/main/java/com/rabie/tv2", "feature/history/src/main/kotlin/com/rabie/tv2", "feature/favorites/src/main/java/com/rabie/tv2", "feature/dlna/src/main/java/com/rabie/tv2", "playback/src/main/java/com/rabie/tv2")
for root in source_roots:
    for source in sources_under(root):
        rel = source.relative_to(ROOT).as_posix()
        if any(source.is_relative_to(root) for root in composition_roots):
            continue
        body = source.read_text(encoding="utf-8", errors="replace")
        if "com.rabie.tv2.data." in body:
            actual_data_references.add(rel)
check(actual_data_references == app_adapter_allowlist,
      "Data may be referenced outside the main composition package only by registered Android/composition owners: "
      f"expected={sorted(app_adapter_allowlist)} actual={sorted(actual_data_references)}")
check(not any(path.startswith(("core/", "feature/", "playback/")) for path in actual_data_references),
      "Core, Feature and Playback source areas must use ports and never import Data")

# 5) Provider workflows consume ports; their implementation adapters stay at the composition edge.
protocol_roots = (
    "app/src/main/java/com/rabie/tv2/features/sources/m3u",
    "app/src/main/java/com/rabie/tv2/features/sources/xtream",
    "app/src/main/java/com/rabie/tv2/features/sources/stalker",
)
protocol_sources = [p for root in protocol_roots for p in sources_under(root)]
check(bool(protocol_sources), "M3U/Xtream/Stalker production source roots must exist")
for source in protocol_sources:
    text = source.read_text(encoding="utf-8", errors="replace")
    if re.search(r"(?m)^\s*import\s+com\.rabie\.tv2\.data\.", text) or "com.rabie.tv2.data." in text:
        errors.append(f"Source protocol implementation reaches Data directly: {source.relative_to(ROOT)}")

# 6) Required feature ownership roots and screen composition structure.
feature_root = ROOT / "app/src/main/java/com/rabie/tv2/features"
legacy_shared_sources = ROOT / "feature/src/main/java/com/rabie/tv2/features"
check(not any(p.suffix in {".kt", ".java"} for p in legacy_shared_sources.rglob("*") if p.is_file()),
      "no production feature implementation may remain in the legacy shared source tree")
check("../feature/src/main/java" not in app_gradle,
      "App must compile its App-owned adapters from app/src, not a shared source tree")
required_features = {
    "main", "home", "login", "sources", "catalogue",
    "live", "movies", "series", "player", "cast", "dlna", "downloads", "favorites", "search",
}
actual_features = {p.name for p in feature_root.iterdir() if p.is_dir()} if feature_root.exists() else set()
actual_features.update(name for name in ("live", "movies", "series")
                       if (ROOT / f"feature/{name}/build.gradle").is_file())
main_host = ROOT / "app/src/main/java/com/rabie/tv2/features/main"
if main_host.is_dir():
    actual_features.add("main")
check(actual_features == required_features,
      f"feature ownership roots changed: expected={sorted(required_features)} actual={sorted(actual_features)}")
check(main_host.is_dir(),
      "Main screen composition, Activity, and binding runtime must be owned by the App host")
for name, owner, test_owner in (
    ("live", "LiveCatalogueFeature191.kt", "LiveCatalogueFeature191Test.kt"),
    ("movies", "MoviesCatalogueFeature191.kt", "MoviesCatalogueFeature191Test.kt"),
    ("series", "SeriesCatalogueFeature191.kt", "SeriesCatalogueFeature191Test.kt"),
):
    module_owner = ROOT / f"feature/{name}/src/main/kotlin/com/rabie/tv2/features/{name}/{owner}"
    test_file = ROOT / f"tests/unit/features/{name}/kotlin/com/rabie/tv2/features/{name}/{test_owner}"
    module_gradle = read(f"feature/{name}/build.gradle")
    check(module_owner.is_file(), f"feature module lacks executable catalogue ownership: {name}")
    check(test_file.is_file() and "testImplementation libs.junit" in module_gradle and
          f"tests/unit/features/{name}/kotlin" in module_gradle,
          f"{name} behavior tests must execute with their feature owner")
    check(not (feature_root / name / owner).exists(), f"{name} ownership must not remain in the legacy feature source set")
check((ROOT / "feature/search/src/main/kotlin/com/rabie/tv2/features/search/SearchFeatureCoordinator191.kt").is_file() and
      "SearchFeatureCoordinator191<Ch>" in (feature_root / "search/MainSearch.kt").read_text(encoding="utf-8"),
      "Search feature orchestration must be owned by the search module and used by the screen adapter")
check((ROOT / "tests/unit/features/search/kotlin/com/rabie/tv2/features/search/SearchFeatureCoordinator191Test.kt").is_file() and
      "tests/unit/features/search/kotlin" in read("feature/search/build.gradle"),
      "Search module regression tests must live under tests/unit/features/search")
check((ROOT / "feature/favorites/src/main/java/com/rabie/tv2/features/favorites/storage/PersonalLibraryPreferences191.kt").is_file() and
      (ROOT / "data/src/main/java/com/rabie/tv2/data/repositories/favorites/SharedPreferencesPersonalLibraryStore191.kt").is_file() and
      "tests/unit/features/favorites/kotlin" in read("feature/favorites/build.gradle") and
      "testImplementation project(':data')" in read("feature/favorites/build.gradle") and
      not re.search(r"(?m)^\s*implementation\s+project\(':data'\)", read("feature/favorites/build.gradle")) and
      (ROOT / "tests/unit/features/favorites/kotlin/com/rabie/tv2/PersonalLibraryIntegrated191Test.kt").is_file(),
      "Favorites must own only its facade while Data owns legacy preference persistence and integration tests cover their contract")
check((ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core/OfflineDownloads148.kt").is_file() and
      not (ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/core/OfflineDownloads148.kt").exists() and
      (ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core/OfflineDownloadManagerGateway148.kt").is_file() and
      (ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core/OfflineDownloadPreflight148.kt").is_file(),
      "downloads platform adapters must be owned by the downloads feature module")
check((ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core/OfflineRecordStore148.kt").is_file() and
      (ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/features/downloads/core/OfflineRecordStore148Test.kt").is_file(),
      "offline record persistence and its Robolectric tests must be owned by downloads")
check("libs.robolectric" in read("feature/downloads/build.gradle"),
      "downloads persistence tests must run with Android SharedPreferences semantics")
check(not (feature_root / "downloads/core/OfflineDownloadManagerGateway148.kt").exists() and
      not (feature_root / "downloads/core/OfflineDownloadPreflight148.kt").exists(),
      "downloads platform adapters must not remain in the legacy feature source set")
check("tests/unit/features/downloads/kotlin" in read("feature/downloads/build.gradle") and
      (ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/features/downloads/core/OfflineDownloadManagerAdapter148Test.kt").is_file() and
      (ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/OfflineDownloadPreflight148Test.kt").is_file(),
      "downloads feature regression tests must execute from the downloads Gradle module")
check((ROOT / "app/src/main/java/com/rabie/tv2/application/composition/catalogue/CatalogueContentComposition191.kt").is_file(),
      "cross-feature catalogue dispatch must be owned by App composition")
check((ROOT / "tests/unit/app/kotlin/com/rabie/tv2/application/composition/catalogue/CatalogueContentDispatch191Test.kt").is_file(),
      "App composition must own catalogue dispatch regression tests")
check("CatalogueContentDispatch191" not in read("feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/session/CatalogueFeatureSession191.kt"),
      "Catalogue feature must not own a cross-feature dispatcher")
check(all(f"implementation project(':feature:{module}')" in app_gradle for module in ("catalogue", "live", "movies", "series")) and
      all(f"{owner}CatalogueFeature191" in read("app/src/main/java/com/rabie/tv2/application/composition/catalogue/CatalogueContentComposition191.kt") for owner in ("Live", "Movies", "Series")) and
      all(f"project(':feature:{module}')" not in read("feature/catalogue/build.gradle") for module in ("live", "movies", "series")),
      "App composition dispatches content modes; Catalogue module has no feature-to-feature dependencies")
check((ROOT / "tests/integration/app/kotlin/com/rabie/tv2/history/WatchHistoryIntegration191Test.kt").is_file(),
      "cross-layer integration test must exist")
check("../tests/integration/app/kotlin" in app_gradle,
      "App integration tests must be part of the Gradle test source set")
application_entry = read("app/src/main/java/com/rabie/tv2/RabieTV2Application.kt")
startup_composition = read("app/src/main/java/com/rabie/tv2/application/composition/ApplicationStartupComposition191.kt")
check("super.onCreate()" in application_entry and "ApplicationStartupComposition191.install()" in application_entry and
      "com.rabie.tv2.data." not in application_entry and
      "installRepositoryFactory" in startup_composition and
      "StalkerResponseLinkAccess191.install" in startup_composition,
      "Application delegates startup Data adapter wiring to the dedicated composition root")
check((ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/search/CrossSourceSearchPort191.kt").is_file(),
      "Playback cross-provider lookup must depend on a Domain-owned port")
composition = sources_under("app/src/main/java/com/rabie/tv2/di/composition/main")
check(len(composition) >= 15, "Main screen composition graph must remain split into focused providers")
check((ROOT / "tools/main-screen-scope-inventory191.txt").is_file(),
      "screen capability inventory must remain available")

# 7) Data adapter implementations must not be placed inside the protocol feature packages.
for name in (
    "XtreamDataPortAdapter191.kt", "StalkerDataPortAdapter191.kt",
    "StalkerHttpTransportAdapter191.kt", "StalkerCatalogueDataAdapter191.kt",
    "StalkerSeriesDataAdapter191.kt", "StalkerSessionDecoderAdapter191.kt",
):
    check((ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main" / name).is_file(),
          f"missing composition-bound adapter: {name}")

# 8) Manifest and signing safeguards remain explicit; secrets are not shipped in source.
manifest = read("app/src/main/AndroidManifest.xml")
check("${applicationId}.fileprovider" in manifest,
      "FileProvider authority must continue to derive from applicationId")
check("RABIE_KEYSTORE" in app_gradle and "RABIE_STORE_PASSWORD" in app_gradle,
      "production signing must remain environment supplied")
tracked_firebase_config = subprocess.run(
    ["git", "ls-files", "--error-unmatch", "app/google-services.json"],
    cwd=ROOT, capture_output=True, text=True, check=False,
)
check(tracked_firebase_config.returncode != 0 and
      "app/google-services.json" in read(".gitignore"),
      "real Firebase configuration must be ignored and excluded from tracked source archives")

# 9) Critical architectural owners and domain ports remain present.
required_paths = (
    "domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackPlayerOwner191.kt",
    "domain/src/main/kotlin/com/rabie/tv2/domain/playback/SurfaceCoordinator191.kt",
    "domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java",
    "feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt",
    "feature/history/src/main/kotlin/com/rabie/tv2/features/history/session/WatchHistoryFeatureSession191.kt",
    "core/src/main/java/com/rabie/tv2/core/settings/SettingsFeatureAccess191.kt",
    "core/src/main/java/com/rabie/tv2/core/settings/KidsModeDefaults191.kt",
    "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/session/SourceFeatureSession191.kt",
    "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/session/SourceProtocolFeatureSession191.kt",
    "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/stalker/Ultimate187Host.kt",
    "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/stalker/PortalScreenPort191.kt",
    "feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/session/CatalogueFeatureSession191.kt",
    "feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/session/CastFeatureSession191.kt",
    "feature/dlna/src/main/java/com/rabie/tv2/features/dlna/session/DlnaFeatureSession191.kt",
    "domain/src/main/kotlin/com/rabie/tv2/domain/history/WatchHistory191.kt",
    "domain/src/main/kotlin/com/rabie/tv2/domain/history/WatchHistoryPersistence191.kt",
    "domain/src/main/java/com/rabie/tv2/domain/sources/BooleanSupplier191.java",
    "data/src/main/java/com/rabie/tv2/data/database/WatchHistoryDatabase191.kt",
    "tests/unit/domain/kotlin/com/rabie/tv2/domain/history/WatchHistory191Test.kt",
    "tests/unit/data/kotlin/com/rabie/tv2/data/database/WatchHistoryDatabase191Test.kt",
    "core/src/main/java/com/rabie/tv2/core/database/README.md",
    "app/src/main/java/com/rabie/tv2/RabieTV2Application.kt",
    "app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt",
    "feature/home/src/main/java/com/rabie/tv2/features/home/HomeBackgroundAccess191.kt",
    "feature/login/src/main/java/com/rabie/tv2/features/login/LoginAuthUi191.kt",
    "feature/login/src/main/java/com/rabie/tv2/features/login/LoginAuthController191.kt",
)
for path in required_paths:
    check((ROOT / path).is_file(), f"critical architecture owner missing: {path}")

if errors:
    print("ARCHITECTURE_CONTRACTS_191_FAIL")
    print("\n".join(errors))
    sys.exit(1)

print(f"ARCHITECTURE_CONTRACTS_191_PASS: {checks} checks; "
      f"Domain={len(domain_sources)} files; Data={len(data_sources)} files; "
      f"protocol_sources={len(protocol_sources)} files; composition={len(composition)} files")
print("NOTE: static source contracts do not replace Gradle/Android/Robolectric/Lint/R8/device validation.")
