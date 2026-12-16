# C83 integration: first selective phase

Input Rabie-c83-fixed.zip MD5 d12ec6e76d4acf817b7e79377a130677. See c83-inventory.md for full path inventory; this is not a claim that every change is merged. Compared with the earlier Rabie22.zip, c83 adds two Domain owners and tests, a page unification check, and changes the Stalker catalogue among other tools/docs.

Integrated the C83 live terminal owner and its unit tests, retaining the newer StalkerLiveMerge191, deleted-item protections, and no-empty-snapshot cache policy. Unified movie/series page dispatch using C83 category kind; retained existing request URL policy and newer page transport. Guard finish/progress against retired leases. Existing request guards do not establish atomic validity with arbitrary concurrent lifecycle changes. The C83 path-encoding candidate behavior is not yet ported. No wholesale overwrite.

Validation: :domain:test, :app:testDebugUnitTest, :app:assembleDebug and tools/audit_project.py passed. No device or real-provider test. Other unique and modified C83 areas remain to be semantically compared and selectively integrated; path presence does not imply completed integration.
