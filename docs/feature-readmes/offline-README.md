# features/offline — المشاهدة دون اتصال
- `ui/` — شاشتا المكتبة والمشغّل المحلي والتنسيق وربط التحميلات بالواجهة
- `core/` — منطق التحميل والسياسات


## Downloads domain lifecycle (191)

The offline feature now uses `domain.offline.OfflineDownloadLifecycle191` as its platform-neutral command/state boundary. `OfflineDownloadManagerGateway148` is the Android data adapter implementing `OfflineDownloadPlatform191`; it maps `DownloadManager` status/reason constants into `OfflineDownloadStatus191` and `OfflineDownloadFailure191`. The UI consumes domain snapshots and no longer interprets Android DownloadManager integer constants.

`OfflineDownloadOperationOwner191` assigns a generation token to each enqueue operation. The production facade obtains ownership before scheduling work, validates it before invoking the adapter, and persists the record only inside `whileOwned`. Removal invalidates the key before deleting the system request, so an older worker cannot commit a late record. Existing preference names, JSON keys, destination directory, file naming, and public facade entry points remain unchanged.

Android `DownloadManager` automatically resumes eligible paused transfers when its system conditions are met, but its public API does not expose a per-download pause/resume command. This stage preserves that existing system-managed behavior; an explicit in-app resume control requires a different transfer engine and is not simulated here.

The `OfflineDownloads148` production orchestration facade is now physically owned by `:feature:downloads` alongside the record store, preflight, and DownloadManager adapter. Its Home/Login entry installer accepts an App-provided launch callback rather than importing the App-owned `OfflineLibraryActivity148`; screen navigation remains in App composition. Storage formats, API entry points, queueing, and operation ownership are unchanged.
