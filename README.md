# v160 LIVE MAC Chromecast handoff trial — BUILT, NOT PUBLISHED

User confirmed159restored live Cast but156 felt faster to display/switch and less buffering. User requested compare156and apply in newupdate. Public remains159; nextpublication needs permission.

156comparison:CastRelay143.java,CastProxyService143.kt,LiveCast142.kt are BYTEIDENTICAL159. playOnCast differs only159sourcepolicy +extension refactor syntax. Do not claim literal156restoration or measured improved performance. Details comparison.json and playOnCast156.txt.

160narrowoptimization:Nova's resolved MAC LIVE URL while already casting+connected is handed to playOnCast explicitly before local prepare, then returns. Avoids local Exo prepare/open only to immediately stop for proxy. Initial cast retains159sourcepolicy. Resolved URL wins over stale previouschannelExoURI. NonHTTP/commands/disconnected/nonlive keep oldpath. No proxy/service/buffer changes;VOD/DLNA/rescue/localplaybackunchanged. Scope/source.diff verify only MainNova/MainCast/version existingfiles changed, plus LiveCastHandoff160.java +12tests. No claims reduction in network stalls;139unit tests/device test false.

Full159backupverifiedbeforeedits:preservation159.json. Same signer;139tests0fail/error;buildsuccessful. APK SHA4aa331564abc1c62b77cabe59a961f9eccb429d45c291c08f7999da02bf404e5. python3 deliverables/restore_cast160.py [--source];both executed hashesverified;persisteddeltas.

APK .cache/trial160/RabieTV2-v160-LiveCast.apk;source .cache/frozen160-source.zip;working .cache/tv2-cast160. No publication160executed.
