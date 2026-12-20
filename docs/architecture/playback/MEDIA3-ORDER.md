# ترتيب عمليات Media3 في المصدر (مولَّد آليًا)

مولَّد بـ `tools/media3_order.py`. الأرقام أرقام أسطر في ملفاتها، بترتيب الظهور، وليست ترتيب التنفيذ الفعلي. اعتمد عليه نقطة بداية لتوثيق كل مسار قبل أي تغيير.

## `features/cast/ui/MainCast.kt`
play@75 → release@116 → stop@118 → pause@169

## `features/dlna/live/MainDlna.kt`
release@92

## `features/guide/PrayerManager.kt`
release@69 → prepare@72

## `features/main/runtime/MainLifecycle191.kt`
pause@24 → stop@25 → clearMediaItems@26 → release@27

## `features/main/ui/MainSurfaceCoordinator191.kt`
setPlayer@18 → setVideoSurface@72 → play@81

## `features/main/ui/MainUi/MainUiEvents191.kt`
seekTo@26

## `features/offline/ui/OfflinePlayerPresentation191.kt`
play@59 → pause@59 → seekTo@59 → seekTo@60 → seekTo@61 → seekTo@66 → play@75 → pause@75 → build@91 → addListener@93 → setMediaItem@95 → prepare@96 → seekTo@96 → release@102

## `features/playback/player/MainPlayer/MainPlayerControls191.kt`
play@31 → pause@31 → seekTo@35

## `features/playback/player/MainPlayer/MainPlayerSetup191.kt`
build@41 → build@68 → addListener@71 → seekTo@76 → stop@102

## `features/playback/player/MainPlayer/MainPlayerSmart191.kt`
setMediaSource@40 → prepare@40 → play@40 → release@69

## `features/playback/player/MainQualityTools.kt`
setMediaItem@34 → prepare@34 → play@34 → pause@50

## `features/playback/player/Media3Preparation191.kt`
setMediaItem@56 → setMediaSource@56 → prepare@56 → play@56

## `features/playback/player/NovaMedia3Adapter191.kt`
pause@72 → stop@72 → clearMediaItems@72 → stop@84 → release@84 → stop@95 → release@95 → stop@132 → setMediaItem@133 → prepare@133 → setPlayWhenReady@133

## `features/playback/player/NovaRecoveryAdapter191.kt`
play@203 → setPlayWhenReady@203 → seekTo@203 → play@211 → setPlayWhenReady@211

## `features/playback/player/PlaybackStartAdapter191.kt`
play@44

## `features/playback/recovery/MainLiveRecovery.kt`
stop@158

## `features/playback/smart/MainFreezeGuard191.kt`
seekTo@33 → setPlayWhenReady@34 → play@35

## `features/playback/smart/MainHeartbeat191.kt`
stop@28

## `features/sources/servers/MainFailover/MainFailoverBackup191.kt`
release@145

## `features/sources/servers/MainFailover/MainFailoverExecution191.kt`
stop@77

