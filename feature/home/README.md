# Home feature ownership

`:feature:home` owns the home preference adapter, immutable account snapshot, and platform-neutral `HomeBackgroundAccess191` capability contract consumed by App's Home adapters. Its inward dependencies are Core Settings access and Domain settings values; Activity-bound UI and the Android background file/downloader implementation remain in `:app`.
