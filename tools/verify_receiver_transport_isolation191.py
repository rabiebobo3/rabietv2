#!/usr/bin/env python3
"""Guard low-level Cast/DLNA transport adapters from screen/feature dependencies."""
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parents[1]
checks = {}

def imports(path):
    text = path.read_text(encoding='utf-8')
    return re.findall(r'^\s*import\s+([\w.*]+)', text, re.M)

dlna = ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/discovery/DlnaDiscovery191.kt'
cast = ROOT / 'feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/ui/CastSessionOwner191.kt'
dlna_imports = imports(dlna)
cast_imports = imports(cast)
checks['DLNA discovery has no feature-to-feature imports'] = not any(x.startswith('com.rabie.tv2.features.') for x in dlna_imports)
checks['DLNA discovery has no Android/UI imports'] = not any(x.startswith(('android.', 'androidx.')) for x in dlna_imports)
checks['Cast SDK owner has no Main screen imports'] = not any(x.startswith('com.rabie.tv2.features.main') for x in cast_imports)
checks['Cast SDK owner uses domain lifecycle contract'] = any(x == 'com.rabie.tv2.domain.screen.SessionLifecycle191' for x in cast_imports)
checks['Cast SDK owner retains explicit SDK listener lifecycle'] = all(x in cast.read_text(encoding='utf-8') for x in ('addSessionManagerListener', 'removeSessionManagerListener', 'lifecycle.close()'))
control = ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaControlTransport191.java'
control_text = control.read_text(encoding='utf-8')
checks['DLNA SOAP transport has no presentation or storage imports'] = not any(x.startswith(('com.rabie.tv2.presentation.', 'com.rabie.tv2.core.storage.', 'com.rabie.tv2.core.common.memory.')) for x in imports(control))
checks['DLNA SOAP transport has permanent close state'] = all(x in control_text for x in ('private boolean closed;', 'public void close()', 'if (closed || commandRevision.get() != ticket) return -1;'))
session = ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/session/DlnaFeatureSession191.kt'
checks['DLNA feature session permanently closes its transport'] = 'control.close()' in session.read_text(encoding='utf-8')
proxy_owner = ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/cast/CastProxySessionOwner191.kt'
checks['Cast proxy request owner has no Main or account dependency'] = not any(x.startswith(('com.rabie.tv2.features.main.', 'com.rabie.tv2.domain.account.')) for x in imports(proxy_owner))
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f'RECEIVER_TRANSPORT_ISOLATION_191_PASS: {len(checks)} checks')
