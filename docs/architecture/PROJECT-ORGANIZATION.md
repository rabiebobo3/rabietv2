# Project-wide organization pass

Base: ef26d5fe6cd033009963bec4595521786eb352fb, preserved as source and signed APK before this pass.

## Scope checked across the entire tree

Every production file/resource in app, data and domain is assigned an owner in `PROJECT-FILES.tsv`. `tools/audit_project.py` regenerates it and checks module ownership. The ordinary Gradle build now rejects unowned source files or new production files absent from the inventory. Generated/build outputs are not source.

## Responsibility changes

- Login and session admission decisions moved to `domain/account/AccountAdmission191`; shared permissive legacy expiry parser moved to `SubscriptionExpiry191`, eliminating the Home/Login duplicate. Messages, Firebase callbacks and token effects remain in Android.
- Home row filtering/order/pin selection and 15-item policy moved to `domain/home/HomeRowsPolicy191`; JSON/view adaptation remains in Home. `presentation/home/HomeRowRenderer191` renders rows with a selection callback rather than owning navigation.
- Home background network/files are now owned by `data/home/HomeBackgroundRepository191`, with guaranteed connection cleanup. Activity schedules work and renders lifecycle-checked completion only.
- Main personal library UI adapters moved into the library feature. Pin preference compatibility writes now belong to `core/storage/HomePicksPreferences191`, not the Activity.
- Nova is grouped into start orchestration, Media3 adapters, recovery adapters and provider adapters. This grouping is not represented as pure domain extraction. Actual HTTP/JSON cross-server fallback work is removed to `data/sources/CrossSourceSearch191`; adapter applies results only to the same source activation/channel selection. Original search passes, capacity, score threshold, URL and timeout constants are retained.
- Prayer astronomy and time formatting moved to `domain/guide/PrayerTimes191`; audio/location/UI stay in the existing Android facade.
- Removed three unused private Home match-label helpers; active MatchPolicy153/provider presentation remains untouched. No unreachable duplicate replacement was added.
- Project-wide Kotlin imports cleaned conservatively; wildcard/implicit-extension imports preserved. Full compilation must validate the result; the cleanup script alone proves no behavior.
- Current boundary documentation separated from historical checkpoint claims. No OTA, signing, package, SDK or provider protocol change.

## Meaning of completion

This pass covers file placement/ownership throughout the project and the additional mixed responsibilities described above. Android screens still contain UI wiring and state bridges; files are not forced to equal sizes. Keeping a screen/controller is not a claim of defect, and no claim is made that all future refactoring ideas have been exhausted. Build/test/lint/shrinker and artifact results must be taken from this pass's delivery verification, never copied from the earlier one.
