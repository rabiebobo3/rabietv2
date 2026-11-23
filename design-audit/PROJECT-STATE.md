# RABIE PRO premium redesign — v152 trial1

## User agreement
Cosmetic redesign authorized. Follow FIVE approved concepts closely, not old flat yellow card. Navy/blue/gold throughout. Preserve every original button/function and existing panel-managed login (username+password, password eye, login, offline downloads). NO server field/protocol tabs in Login. No button removal or relocation into Settings approved. No public Firebase/app deployment authorized. Protect player functionality, Cast, DLNA, proxy, rescue, cache and offline logic.

## Baselines / source
- Public151 unchanged, still in Git backup/v151-handover at4459051ad8133b06d2fc6c11a8cc938283b5b588, GitHub preserved release and canonical handover.
- Frozen exact151 source: deliverables/RabieTV2-v151-FROZEN-before-design.zip (key excluded, original retained in tv2-live151/app/debug.keystore and private archive).
- Extracted151 tree consolidated into frozen ZIP after byte-for-byte verification to save quota. tv2-live151 now contains key only; restore source from ZIP when needed.
- Working source: tv2-design152, versionCode152 /7.0-premium-design-trial1.
- Private design backup branch: design/v152-premium-trial1; latest verified commit in git-backup152.json.

## Approved images
Full resolution originals preserved in Git under design-reference/*.png. Local design-preview/*.png are reduced previews only, after verifying original upload blob hashes. Approved: premium-home-final.png, premium-channels-final.png, premium-movies-final.png, login-navy-gold-new.png, matches-navy-gold-new.png. See original hashes in space-management152.json. Cached originals remain .cache/design-originals while current sandbox survives; Git is persistent source.

## Implementation done
- New standalone background artwork asset (no flattened UI), shared native gradient cards, input states, button states, gold focus and navigation styling.
- Home rebuilt with three feature tiles retaining original bound view types/IDs and all original controls; horizontally scrollable long header, separate content rows and lower action row. Approved concept artwork cropped for illustrative category assets. Existing background customization remains user-controlled.
- Login cosmetics and approved brand art; two credential fields only. Native controls, error/progress/offline entry retained. Portrait and layout-land variants.
- XML dialogs, catalogue lists/poster styling, main small-player surrounding panels and shared player button resources themed. Main original Kotlin changes limited to text focus colors/category selected state and cosmetic dialog-builder substitutions.
- PremiumDialogBuilder152 applies consistent appcompat dialog surface/list selector/action button styling to Login/Home/Main builders; preserves action ordering and callbacks. This includes settings/account, NOT a brand-new custom account layout.
- PremiumMatchRow152 displays existing parsed fixture names/time/status as balanced rows. Data fetching, parsing, ordering and existing GMT timing unchanged. No invented team crests or live schedules. It does NOT yet reproduce reference team crest artwork because existing presentation data has no supplied crest mapping.

## Verification and limitations
Build passed and66 existing unit tests passed0fail/0error (see test-build152.json). Final rebuild after adding landscape login also passed (landscape152.log). Signature matches151 signer51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622. No emulator/device rendering or pixel-match validation has run. DO NOT claim exact visual match, complete all-screen device acceptance or crash fix. User-reported151 TextView crash remains unconfirmed root cause, not repaired here.
Only preexisting Kotlin files changed: HomeActivity.kt, MainActivity.kt, LoginActivity.kt; other preexisting Java/Kotlin unchanged. source152.diff and protected-scope152.json record audit. New UI-only helper classes. Manifest unchanged.

## APK / persistence / quota
Full APK in .cache/trial152/RabieTV2-v152-design-trial1.apk is a downloadable CURRENT-session artifact; .cache/build are not persisted in snapshots.
Exact signed APK is persistently represented by deliverables/RabieTV2-v152-design-trial1.bsdiff against151 APK in canonical handover. Standard-library deliverables/restore_design152_apk.py reconstructs it and verifies SHA256 from artifact152.json. Recompute patch and artifact hash AFTER latest rebuild before handing off.
Toolchain installed under .cache/design-toolchain; Gradle user home .cache/gradle152. Keep cache/toolchain out of persisted root.
Private history recompression experiment did NOT save space, was NOT adopted. Original PRIVATE-Workspace-History.tar.xz hash616e53183e3908660abb9f0bc80215b7f82d65267e601e9dd18e194eaf281383 unchanged. Ignore failed trial archive in .cache.
Only unselected generated alternate images were discarded. SDK metadata deleted only if hash covered by history archive. One original old login upload consolidated into verified existing private history. Other user uploads retained.
Large cleanup-audit JSONs losslessly gzipped: history-manifest.json.gz, removal-plan.json.gz, covered-content-hashes.json.gz. Read via gzip, old .json paths no longer loose.
Space near128MiB snapshot limit; inspect final-space152.json. Avoid persisting full APK copy or redundant archives. Final safety check needed after docs/build. No cloud subscriber data writes.

## Next
Complete final build/patch refresh, ensure design Git backup includes layout-land and latest reports. Present trial APK as first visual iteration, not final exact match. Obtain real device screenshots for visual correction. Further all-screen QA and weak-device performance remain pending; do not request publication permission as if testing already passed.
