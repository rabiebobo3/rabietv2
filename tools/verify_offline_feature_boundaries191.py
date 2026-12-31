#!/usr/bin/env python3
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/core"
MODULE = ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core"
DOMAIN_POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflinePolicy148.kt"
DOMAIN_TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/OfflinePolicy148Test.kt"
LIFECYCLE = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflineDownloadLifecycle191.kt"
LIFECYCLE_TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/OfflineDownloadLifecycle191Test.kt"
ADAPTER_TEST = ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/features/downloads/core/OfflineDownloadManagerAdapter148Test.kt"
manager = (MODULE / "OfflineDownloads148.kt").read_text()
STORE = ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core/OfflineRecordStore148.kt"
STORE_TEST = ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/features/downloads/core/OfflineRecordStore148Test.kt"
PLAYER_PRESENTATION = ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/ui/OfflinePlayerPresentation191.kt"
APP_PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/ui/OfflinePlayerPresentation191.kt"
store = STORE.read_text()
resource_contract = (ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/ui/OfflinePlayerResources148.kt").read_text()
resource_adapter = (ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/ui/OfflinePlayerResourcesAdapter148.kt").read_text()
player_presentation = PLAYER_PRESENTATION.read_text()
resource_fields = set(re.findall(r"val\s+(\w+)\s*:\s*Int", resource_contract))
resource_mappings = set(re.findall(r"^\s*(\w+)\s*=\s*R\.", resource_adapter, re.MULTILINE))
resource_uses = set(re.findall(r"uiResources\.(\w+)", player_presentation))
gateway = (MODULE / "OfflineDownloadManagerGateway148.kt").read_text()
preflight = (MODULE / "OfflineDownloadPreflight148.kt").read_text()
checks = {
    "orchestrator delegates persistence": "recordStore.read" in manager and "recordStore.write" in manager,
    "orchestrator does not encode JSON persistence": "JSONArray" not in manager and "JSONObject" not in manager,
    "record persistence and public row model are owned by downloads module": STORE.exists() and "data class OfflineDownloadRecord148" in store and not (BASE / "OfflineRecordStore148.kt").exists(),
    "record store regression tests execute with downloads module": STORE_TEST.exists() and "OfflineRecordStore148Test" in STORE_TEST.read_text(),
    "record store owns legacy preference key": '"offline148"' in store and '"items"' in store,
    "DownloadManager isolated in data adapter": "DownloadManager." not in manager and "DownloadManager." in gateway,
    "domain lifecycle has no Android dependency": LIFECYCLE.exists() and "interface OfflineDownloadPlatform191" in LIFECYCLE.read_text() and "android." not in LIFECYCLE.read_text(),
    "Android adapter implements domain port": "OfflineDownloadPlatform191" in gateway and "OfflineDownloadSnapshot191" in gateway,
    "domain lifecycle is wired by production facade": "OfflineDownloadLifecycle191(gateway(context), operationOwner)" in manager and "lifecycle(app).enqueue(token" in manager,
    "stale operation ownership checked before persistence": "whileOwned(token)" in manager and "operationOwner.invalidate(key)" in LIFECYCLE.read_text() and "fun delete(id: Long)" in LIFECYCLE.read_text(),
    "domain lifecycle regression tests exist": LIFECYCLE_TEST.exists() and "invalidatedOperationCannotCommitAfterRemoval" in LIFECYCLE_TEST.read_text(),
    "adapter mapping contract tests exist": ADAPTER_TEST.exists() and "mapsPlatformFailureReasonsIntoDomainCategories" in ADAPTER_TEST.read_text(),
    "HTTP connection isolated in preflight": "HttpURLConnection" not in manager and "HttpURLConnection" in preflight,
    "header allowlist and CRLF rejection retained in domain": "OfflinePreflightPolicy191.safeHeaders" in preflight and (lambda p: "allowedHeaders" in p and "contains('\\r')" in p and "contains('\\n')" in p)((ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflinePreflightPolicy191.kt").read_text()),
    "download policy owned by pure domain module": DOMAIN_POLICY.exists() and "package com.rabie.tv2.domain.downloads" in DOMAIN_POLICY.read_text() and not (BASE / "OfflinePolicy148.kt").exists(),
    "all production callers use domain policy": all("com.rabie.tv2.features.downloads.core.OfflinePolicy148" not in p.read_text() for p in (ROOT / "app/src/main").rglob("*.kt")),
    "download eligibility rule is owned by Domain": "fun canDownload(isFavorite: String, streamType: String, contentType: String, parentId: String)" in DOMAIN_POLICY.read_text() and "OfflinePolicy148.canDownload(c.isF, c.streamType, getT(c), c.pid)" in (ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/ui/MainDownloads.kt").read_text(),
    "download eligibility tests cover favorite, movie, episode, series root and child": DOMAIN_TEST.exists() and "downloadEligibilityPreservesMovieEpisodeAndSeriesRules" in DOMAIN_TEST.read_text(),
    "policy tests moved with domain rules": DOMAIN_TEST.exists() and "class OfflinePolicy148Test" in DOMAIN_TEST.read_text(),
    "legacy public facade preserved": "fun enqueue(" in manager and "fun records(" in manager and "fun states(" in manager,
    "Downloads owns offline playback validation and resume persistence": (MODULE / "OfflinePlaybackSession148.kt").is_file() and "OfflinePlaybackSession148(this)" in PLAYER_PRESENTATION.read_text() and all(token in (MODULE / "OfflinePlaybackSession148.kt").read_text() for token in ["OfflineDownloadStatus191.SUCCEEDED", "OfflinePolicy148.format", "SettingsFeatureAccess191.readLong", "SettingsFeatureAccess191.write", "kidsModeEnabled"]) and "SettingsFeatureAccess191" not in PLAYER_PRESENTATION.read_text(),
    "Downloads owns the player presentation behind an App resource adapter": PLAYER_PRESENTATION.is_file() and not APP_PLAYER.exists() and "OfflinePlayerResources148" in PLAYER_PRESENTATION.read_text() and "OfflinePlayerResourcesAdapter148.create()" in (ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/ui/OfflinePlayerActivity148.kt").read_text() and "player_full_shared150" in resource_adapter,
    "App maps all typed player resource IDs and feature uses no App R class": resource_fields == resource_mappings == resource_uses and "com.rabie.tv2.R" not in player_presentation,
    "offline playback session regression test covers typed resume persistence": (ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/features/downloads/core/OfflinePlaybackSession148Test.kt").is_file() and "resumeWritesKeepTypedValueAndOriginalOfflineNamespace" in (ROOT / "tests/unit/features/downloads/kotlin/com/rabie/tv2/features/downloads/core/OfflinePlaybackSession148Test.kt").read_text(),
    "Downloads owns local-file Media3 configuration behind an app error callback": (ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/ui/OfflineLocalPlayer148.kt").is_file() and "Uri.fromFile(entry.file)" in (ROOT / "feature/downloads/src/main/java/com/rabie/tv2/features/downloads/ui/OfflineLocalPlayer148.kt").read_text() and "OfflineLocalPlayer148.create(this, entry)" in PLAYER_PRESENTATION.read_text() and "ExoPlayer.Builder" not in PLAYER_PRESENTATION.read_text() and "api libs.media3.exoplayer" in (ROOT / "feature/downloads/build.gradle").read_text(),
    "Downloads module owns orchestration without naming the App Activity": "fun installEntry(entry: android.view.View?, openLibrary: () -> Unit)" in manager and "OfflineLibraryActivity148" not in manager and not (BASE / "OfflineDownloads148.kt").exists(),
}
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
if failed:
    raise SystemExit(1)
print(f"OFFLINE_FEATURE_BOUNDARIES_PASS: {len(checks)} checks")
