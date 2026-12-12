# RabieTV2 R34 integrated — TEST ONLY

Base: rabie34-fixes-source.zip, with concurrent M3U cancellation and redacted source command diagnostics adapted from the previous movie-fix candidate. Corrects lifecycle player access contract compilation; contains test-only compatibility fixes.

- `:app:assembleDebug`: passed, after source changes; this is a debug APK, not a release.
- `:domain:test`: 520 tests, 0 failures/errors/skips.
- `:app:testDebugUnitTest` filtered to PlaylistDownloaderTest and CrossSourceSearch191Test: 12 tests passed.
- Full app test suite, Lint and Release/R8 were not run. Not tested on a phone or TV.
- The built APK has an EMPTY TMDB API key: movie metadata lookup will not work in this APK. Playback is expected to continue if metadata fails, but this has not been device-tested.
- package com.rabie.tv2, versionCode 191. APK certificate SHA256: 51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622; matches reference APK certificate, not verified directly against installed app. Do not uninstall the installed app to work around a conflict.
- APK SHA256: 98326169610114a695d4c4f5381b04f49ee5b65093c78e89a636e3bbf95e16ad
- Source ZIP SHA256: 34cad449cadd173c11c49f77e6d0e60c6589a42a233e917aaf278b83c8795a4d
- No keystore is included in the source ZIP. Do not deploy or distribute as a release.
