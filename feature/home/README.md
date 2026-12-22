# Home feature ownership

`:feature:home` owns the home preference adapter, immutable account snapshot, and platform-neutral capability contracts (`HomeBackgroundAccess191`, `HomePrayerAccess191`, and `HomeMainNavigator191`) consumed by App's Home adapters. App composition supplies the Guide prayer/match adapter and Main navigation adapter; Home screen logic does not directly call `PrayerManager` or `MainActivity`. Its inward dependencies are Core Settings access and Domain settings values; Activity-bound UI and Android background file/downloader implementation remain in `:app`.
