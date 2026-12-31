#!/usr/bin/env python3
"""Enforce an Android Application entrypoint with startup adapters owned by composition."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
entry_path = ROOT / 'app/src/main/java/com/rabie/tv2/RabieTV2Application.kt'
composition_path = ROOT / 'app/src/main/java/com/rabie/tv2/application/composition/ApplicationStartupComposition191.kt'
manifest_path = ROOT / 'app/src/main/AndroidManifest.xml'
gradle_path = ROOT / 'app/build.gradle'
entry = entry_path.read_text()
composition = composition_path.read_text()
manifest = manifest_path.read_text()
gradle = gradle_path.read_text()
checks = {
    'Application remains a thin Android entrypoint': 'class RabieTV2Application : Application()' in entry and 'super.onCreate()' in entry and 'ApplicationStartupComposition191.install()' in entry and 'com.rabie.tv2.data.' not in entry,
    'startup composition owns both process-wide adapter registrations': 'SettingsFeatureAccess191.installRepositoryFactory' in composition and 'SharedPreferencesSettingsRepository191(preferences)' in composition and 'StalkerResponseLinkAccess191.install(StalkerResponseDecoder::extractUrlFromResponse)' in composition,
    'startup registration runs after Application initialization and only once per onCreate': entry.index('super.onCreate()') < entry.index('ApplicationStartupComposition191.install()') and entry.count('ApplicationStartupComposition191.install()') == 1,
    'manifest keeps the existing Application component identity': 'android:name="com.rabie.tv2.RabieTV2Application"' in manifest,
    'default launcher label remains RabieTV2, not a comparison build label': "manifestPlaceholders = [appLabel: 'RabieTV2']" in gradle and 'Rabie23 Compare' not in gradle,
    'new composition owner is included in the generated production inventory': 'app/src/main/java/com/rabie/tv2/application/composition/ApplicationStartupComposition191.kt' in (ROOT / 'docs/generated/PROJECT-FILES.tsv').read_text(),
}
for label, passed in checks.items():
    print(('PASS' if passed else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'APPLICATION_STARTUP_COMPOSITION_191_PASS: {len(checks)} checks')
