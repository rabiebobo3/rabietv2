# v154 R branding + safe back navigation — NOT PUBLISHED

User confirmed153 successful. Requested row logos physically RIGHT, approved generated circular gold R/navy icon, same icon for phone/AndroidTV, coordinated R welcome screen, and prevent unintended Home/exit. Authorized preserve153 then implement, but NOT154 public deployment.

## Frozen153
- Full byte-verified Firebase backup updates/rabie_tv2_backup_v153; public stays153. Evidence firebase-backup153.json.
- Original source ZIP byte verified; then represented economically as deliverables/RabieTV2-v153-FROZEN-source.bsdiff against retained152-FROZEN-source.zip. restore_frozen153_source.py rebuilds originalZIP exactly; SHA in source153-persistence.json. Unpacked153 source consolidated after verification; tv2-matches153 now retains signing key only (build outputs may remain excluded). Source153 also preserved in existing Git feature/v153-arabic-matches.

## Working implementation
Source tv2-brand154, version154 /7.2-R-brand-navigation-trial.
- Shared item_channel.xml forces LTR physical row structure with text first and logo last/right; Arabic/Latin text direction locale; all prior IDs and adapters preserved. Same row used by categories/channels/side lists, columns not swapped.
- Chosen generated R is alpha-masked/cropped, used for group_logo and app_logo fallback; channel actual logos preserved.
- Legacy phone launcher PNGs all5densities, round variants; adaptive26+ and33+ including monochrome mask; foreground disk fits66dp safe zone in108dp canvas. AndroidTV16:9 RABIE PRO banner. Native login launch theme API23+ and Android12+ branding. API21/22 uses plain navy startup then actual branded login.
- Existing login fields and panel/auth flow unchanged; only logo artwork/theme/back behavior changed. Login portrait/landscape assets updated. Home header R wordmark, Home welcome overlay R + Arabic welcome, Main welcome uses R. Removed forced1600/2000ms splash gates;180ms first-frame cosmetic transition, no waiting on fixed timer or extra welcome after Home.
- New ExitConfirm154 inflates existing yes/no exit dialog, focuses NO by default, finishes task ONLY inside explicit yes listener. No finish/minimize if displaying confirmation fails.
- Home/Login hardware Back and AppCompat back callbacks show confirmation instead of moveTaskToBack. Main root Back asks stay/Home/exit; Home requires explicit positive click, exit requires another explicit yes. Existing nested folder, fullscreen, overlay/side-panel back actions retained. Existing full dispatchKeyEvent block byte-identical. Drag cancellation mirrored for gesture back.
- returnToHome failure now stays put with feedback, not task-background fallback. No interception of system Home; cannot prevent Android low-memory kill/crash/force-stop. Auth routing and security remain unchanged.

## Verification
Build succeeded,87unit tests0fail0error (includes7 new pure back-route tests). Same signer51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622. Static row placement, adaptive safe-zone, density/alpha sizes, all original screen IDs/two credential fields/permissions checked. Existing source changed ONLY Main/Home/Login. All other original source byte-identical (player/Cast/DLNA/proxy/rescue/offline/matches153). Evidence verification.json/source.diff/test-results/signature154.txt.
No real-device validation. Do not claim preventing every crash or perfect native launcher rendering on every device. User153 TextView crash not specifically fixed.

## Artifacts / backups / quota
Full APK current-session .cache/trial154/RabieTV2-v154-RBrand.apk, size12956632 SHA0c639c740583c50a6a6977e0dea4706001cbb2e334706f7d6d828a6b95f5bdf6.
Persistent APK delta deliverables/RabieTV2-v154-RBrand.bsdiff against153, restore_brand154_apk.py reconstructs with standard-library existing152/153 restore chain. Build/cache folders excluded from snapshots.
Full approved R icon and two original Facebook design-reference images will be preserved in private Git before reducing local previews for quota; see Git/space reports. Only unselected generated alternative discarded. No personal browser/account screenshots to be uploaded.
Next: verify restorations, source backup in new Git branch, complete space check and deliver trial. PUBLIC154 NOT AUTHORIZED; public remains153. Do not repeat already implemented changes or rerun .cache generation scripts on edited tree. Device tests for right alignment, launcher/TV banner, back confirmations, playback/Cast remain pending.
