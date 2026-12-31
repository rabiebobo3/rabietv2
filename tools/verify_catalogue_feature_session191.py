#!/usr/bin/env python3
"""Checks the Main-screen catalogue state is created by one screen-scoped owner."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
owner = read('feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/session/CatalogueFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt')
checks = {
 'owner contains catalogue store, presentation and refresh state': all(x in owner for x in ['val store = CatalogueStore191', 'val screen = CatalogueScreenState', 'val navigation = ScreenNavigationState191', 'val refresh = CatalogueRefreshState191', 'val refreshView = CatalogueRefreshViewState156()']),
 'owner contains Stalker paging, search and personal library state': all(x in owner for x in ['val stalkerScreen = StalkerScreenState191', 'val search = SearchSession191', 'val personalLibrary = PersonalLibrary191']),
 'composition constructs one screen-scoped session owner': 'private val catalogueFeatureSession191 get() = featureSessions191.catalogue' in composition and 'catalogue = CatalogueFeatureSession191(' in read('app/src/main/java/com/rabie/tv2/di/composition/main/MainFeatureSessions191.kt'),
 'compatibility accessors delegate to the same owner': all(f'get() = catalogueFeatureSession191.{x}' in composition for x in ['store','screen','navigation','refresh','stalkerScreen','search','personalLibrary']),
 'refresh binding receives the feature-owned viewport snapshot': '{ catalogueFeatureSession191.refreshView }' in read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenCatalogueGraph191.kt') and 'catalogueRefreshViewState156.capture(' in read('app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt') and 'catalogueRefreshViewState156.take()' in read('app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt'),
 'generic Android view bindings no longer own catalogue refresh state': 'refreshView156' not in read('app/src/main/java/com/rabie/tv2/presentation/screen/MainViewBindings191.kt'),
 'screen destroy closes the owned search session': 'featureSessions191.close()' in composition and 'catalogue.closeSearch()' in read('app/src/main/java/com/rabie/tv2/di/composition/main/MainFeatureSessions191.kt'),
 'owner is not a process singleton': 'object CatalogueFeatureSession191' not in owner,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'CATALOGUE_FEATURE_SESSION_191_PASS: {len(checks)} checks')
