> ملاحظة حالة: هذا سجل تاريخي لفرع الاستعادة التجريبي الذي كان يستخدم `com.rabie.tv2.compare23`. لا يمثل معرّف البناء الحالي بعد إعادة تنظيم RabieTV2 191؛ المرجع الحالي هو [REORGANIZATION-MASTER-191-AR.md](../architecture/REORGANIZATION-MASTER-191-AR.md)، و`applicationId` الحالي مثبت على `com.rabie.tv2`.

# Rabie23 architecture recovery: INCOMPLETE / Debug build available

This branch starts with reconstructed Rabie23 source from recovery/rabie23-source at 47aa136. The original lost source cannot be claimed identical; no features from other branches were merged.

## Changes
- Stalker workflow scopes expose separate session, catalogue and series contracts combining their needed transport with existing focused data contracts. The composition adapter remains the implementation.
- Session ownership guard now checks the actual screen-owned session aggregate and shared playback players/commands. DLNA teardown guard checks permanent `close` and transport retirement rather than the obsolete `cancelCommand` spelling.
- Screen capability guard now compares an explicit sorted 352 path/scope/method inventory. The old hard-coded count was 354 while both the original Rabie23 archive and recovered tree contained 352. This replacement catches added, removed and renamed methods against the audited current baseline but does not establish why an older expectation was 354 or prove no earlier method was lost.
- Removed stale imports and repaired several unit-test imports, constructors and test package placement. The lifecycle reference test now explicitly includes the three added playback-generation hooks; it no longer asserts byte-for-byte parity with the older lifecycle without hooks. Failure paths still compared against this extended model.
- Fixed readiness poller so a replay that synchronously starts a new activation does not clear that new activation's silent flag. Its prior failing regression test now passes in the Domain run.
- Fixed an early return from empty/missing Stalker pages so the accepted parsing path can deliver its terminal completion; 4 previously failing App tests now pass. Actual provider behavior requires device/provider testing.

## Verification and limits
- `:app:assembleDebug` succeeded after the latest production change with BOTH Gradle architecture guards enabled. No `-x` skips. Debug APK SHA-256: 5151ba7fcbcfdeeb6dcac63a8da6635d0228c51b3d2c1da5a6627dd2bb7caf94.
- `:domain:test`: 774 tests, 0 failures after the readiness fix. Tests include the modified lifecycle model mentioned above.
- `:app:testDebugUnitTest`: 951 tests, 14 failed, 937 passed. This is NOT a complete verified implementation. Known failures include Stalker callback ownership/exception cases, cross-source search concurrency, Xtream callback behavior, and source architecture/ownership checks; analyze tests and code individually, do not disable or rewrite expectations merely to pass.
- 93/93 tools/verify_*.py passed; project audit assigned 611 production files/resources. Static checks are not a substitute for runtime tests.
- No device, actual provider, Cast or DLNA testing of this new build. Previously observed phone success applies only to the earlier APK.
- App ID remains com.rabie.tv2.compare23; Debug signed with locally held key, no key stored in repo. A downloaded build can update an installed app only with compatible package/version/signature. Preserve data before uninstalling. Firebase config used locally is not committed; changing a JSON package name does not register a new Firebase client. The user's earlier successful login is not proof every Firebase service or account works. Cloud data may be shared.
- The normal build requires local app/google-services.json and signing environment variables; README RECOVERY-AR.md documents local prerequisites. Never commit real signing secrets.
