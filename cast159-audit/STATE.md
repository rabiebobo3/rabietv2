# v159 Chromecast LIVE source trial — built, not published

Public update remains158. Explicit permission needed before publishing159.
Full158 Firebase backup verified before edits: preservation158.json.

Comparison:157/158 MainCast,MainNova,MainPlayer,Cast service,DLNA paths byte-identical. No direct158 Cast change found; do not claim exact regression cause. Older restoration code already reads prepared Exo URI in direct142 path. Unified proxy path ignored it except rescue.159 uses valid prepared HTTP(S) URI for LIVE only, otherwise legacy source. Nova prepares resolved live URL before castCurrent; generic player prepares current channel before castCurrent. Does not use previously playing URI after changing channel under these paths. Source selected before stop. No proxy bypass,format rewrite,credential changes,VOD/DLNA/rescue edits. Device confirmation still required.

127 unit tests pass,0 failures/errors;assemble success,same signer, resources/other existing files identical158. MainCast source selection +version +new pure policy/tests only. See source.diff,scope.json,verification.json,signature159.txt.
Restore: python3 deliverables/restore_cast159.py [--source]; both modes executed and hashes verified. APK .cache/trial159/RabieTV2-v159-LiveCast.apk; source .cache/frozen159-source.zip. Persistent deltas in deliverables.
