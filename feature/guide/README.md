# Guide feature ownership

`:feature:guide` owns Guide prayer-location, city-selection, and weather presentation policies. Home adapts the existing `PrayerManager` through the injected `HomePrayerAccess191` capability. The match-row UI is owned by `:feature:home` because Home is its production consumer; the shared `premium_tile152` drawable is owned by `:core` UI resources.
