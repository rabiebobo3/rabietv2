# Rabie TV2 — preserved v151 snapshot

Private project snapshot made for continuity. Public Firebase update151; backup150; architectural reference145. The existing main branch is not modified by this snapshot branch.

Read handover/HANDOVER-AR.md first. The project source is directly at this repository root. References in handover/START-HERE.md to apks/ apply to the separate downloadable handover bundle; use handover/tools/recover_apk.py to recover and verify APKs from Firebase when working from Git alone.

This branch does not contain GitHub tokens, SSH private keys or the Android signing keystore. The owner holds them in a separate PRIVATE-ACCESS archive. Copy the original keystore to app/debug.keystore locally before signing; do not generate a replacement.

Build with JDK17, Gradle8.5, Android SDK34. See the Arabic handover for verified commands and memory limits. v151 passed66 unit tests with0 failures/errors; no device test confirmed yet. DNS is pending but its previously agreed specification was not recovered: do not invent it.
