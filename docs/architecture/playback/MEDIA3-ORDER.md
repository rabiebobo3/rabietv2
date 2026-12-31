# ترتيب عمليات Media3 في المصدر (مولَّد آليًا)

مولَّد بـ `tools/media3_order.py`. الأرقام أرقام أسطر في ملفاتها، بترتيب الظهور، وليست ترتيب التنفيذ الفعلي. اعتمد عليه نقطة بداية لتوثيق كل مسار قبل أي تغيير.

## `feature/downloads/ui/OfflineLocalPlayer148.kt`
build@22 → addListener@34 → setMediaItem@37 → seekTo@38 → prepare@39 → release@43

## `feature/downloads/ui/OfflinePlayerPresentation191.kt`
play@66 → pause@66 → seekTo@66 → seekTo@67 → seekTo@68 → seekTo@73 → play@82 → pause@82 → release@102

## `features/cast/ui/MainCast.kt`
play@94 → release@135 → stop@137 → pause@191

## `features/dlna/live/MainDlna.kt`
release@112

## `features/main/runtime/MainLifecycle191.kt`
pause@38 → stop@39 → clearMediaItems@40 → release@41

## `features/main/ui/MainSurfaceCoordinator191.kt`
setPlayer@30 → setVideoSurface@84 → play@93

## `features/main/ui/MainUi/MainUiEvents191.kt`
seekTo@41

## `features/player/commands/PlaybackStartAdapter191.kt`
play@26 → pause@27 → stop@28

## `features/player/engine/NovaMedia3Adapter191.kt`
pause@83 → stop@83 → clearMediaItems@83 → stop@95 → release@95 → stop@106 → release@106 → stop@143 → setMediaItem@144 → prepare@144 → setPlayWhenReady@144

## `features/player/player/MainPlayer/MainPlayerControls191.kt`
play@39 → pause@39 → seekTo@43

## `features/player/player/MainPlayer/MainPlayerSetup191.kt`
build@55 → build@82 → addListener@85 → seekTo@90 → stop@116

## `features/player/player/MainPlayer/MainPlayerSmart191.kt`
setMediaSource@52 → prepare@52 → play@52 → release@81

## `features/player/player/MainQualityTools.kt`
setMediaItem@45 → prepare@45 → play@45 → pause@61

## `features/player/recovery/MainLiveRecovery.kt`
stop@122

## `features/player/recovery/NovaRecoveryAdapter191.kt`
play@243 → setPlayWhenReady@243 → seekTo@243 → play@251 → setPlayWhenReady@251

## `features/player/watchdog/MainFreezeGuard191.kt`
seekTo@35 → setPlayWhenReady@36 → play@37

## `features/player/watchdog/MainHeartbeat191.kt`
stop@34

## `features/sources/servers/MainFailover/MainFailoverBackup191.kt`
release@193

## `features/sources/servers/MainFailover/MainFailoverExecution191.kt`
stop@102 → stop@105
