#!/usr/bin/env python3
"""Keep cached-link lifetime classification in the Catalogue feature owner."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/cache/CatalogueCachePolicy191.kt"
TEST = ROOT / "tests/unit/features/catalogue/kotlin/com/rabie/tv2/features/catalogue/cache/CatalogueCachePolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainSmartCache.kt"
policy, test, adapter = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER))
checks = {
    "Catalogue feature owns link-key TTL classification": "fun linkTtlMillis(cacheKey: String): Long" in policy and 'cacheKey.startsWith("lv:")' in policy and "fun isExpired(nowMillis: Long, storedAtMillis: Long, ttlMillis: Long): Boolean" in policy,
    "App delegates expiry classification and retains cache eviction effects": "CatalogueCachePolicy191.linkTtlMillis(key)" in adapter and "CatalogueCachePolicy191.isExpired(System.currentTimeMillis(), t," in adapter and "playbackLinkCache191.linkCacheUrl.remove(key)" in adapter and 'key.startsWith("lv:")' not in adapter and " - t > " not in adapter,
    "feature regression tests cover prefix and strict expiry boundary": "linkTtlRetainsLegacyCaseSensitiveLivePrefixRule" in test and "expirationKeepsStrictGreaterThanBoundary" in test,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_LINK_TTL_POLICY_191_PASS: {len(checks)} checks")
