# ترتيب عمليات Media3 في المصدر (مولَّد آليًا)

مولَّد بـ `tools/media3_order.py`. الأرقام أرقام أسطر في ملفاتها، بترتيب الظهور، وليست ترتيب التنفيذ الفعلي. اعتمد عليه نقطة بداية لتوثيق كل مسار قبل أي تغيير.

## `features/cast/ui/MainCast.kt`
play@129 → release@177 → stop@179 → pause@230

## `features/dlna/live/MainDlna.kt`
release@193

## `features/guide/PrayerManager.kt`
release@107 → prepare@110

## `features/main/runtime/MainLifecycle191.kt`
pause@66 → stop@67 → clearMediaItems@68 → release@69 → stop@116 → stop@117 → stop@118

## `features/main/ui/MainSurfaceCoordinator191.kt`
setPlayer@16 → setVideoSurface@69 → play@78

## `features/main/ui/MainUi.kt`
seekTo@270

## `features/offline/ui/OfflinePlayerActivity148.kt`
play@55 → pause@55 → seekTo@55 → seekTo@56 → seekTo@57 → seekTo@62 → play@71 → pause@71 → build@87 → addListener@89 → setMediaItem@91 → prepare@92 → seekTo@92 → release@98

## `features/playback/player/MainNova.kt`
pause@123 → stop@123 → clearMediaItems@123 → stop@138 → release@138 → stop@149 → release@149 → stop@185 → setMediaItem@186 → prepare@186 → setPlayWhenReady@186 → play@635 → setPlayWhenReady@635 → seekTo@635 → play@643 → setPlayWhenReady@643

## `features/playback/player/MainPlayer.kt`
setMediaSource@100 → prepare@100 → play@100 → setMediaItem@138 → setMediaSource@138 → prepare@138 → play@138 → release@191 → build@203 → setMediaItem@222 → setMediaSource@222 → prepare@222 → play@222 → build@251 → addListener@254 → seekTo@259 → stop@285 → play@417 → play@427 → pause@427 → seekTo@429

## `features/playback/player/MainQualityTools.kt`
setMediaItem@85 → prepare@85 → play@85 → pause@101

## `features/playback/smart/MainFreezeGuard191.kt`
seekTo@32 → setPlayWhenReady@33 → play@34

## `features/playback/smart/MainHeartbeat191.kt`
stop@14

## `features/sources/servers/MainFailover.kt`
release@198 → setPlayer@201 → stop@325

