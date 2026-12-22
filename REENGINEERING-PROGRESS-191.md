
## Continuation 134 — Live failover probe policy extracted to Domain

- Extracted live mirror candidate rotation, probe query construction, and primary probe URL selection into Android-free `LiveFailoverProbePolicy191`.
- Kept the existing behavior: advance only one mirror slot (even when it is active or has no URL), do not scan ahead, trim mirror URLs, append a unique query token correctly, prefer primary URL over MAC, and retain the legacy case-insensitive broad `http` prefix rule.
- Updated the player recovery adapter to delegate those decisions and added Domain unit tests plus a wiring guard. The integrated static verifier passes 120 audit/guard tools and the ownership audit assigns 656 production files/resources. Local Domain JUnit execution remains unavailable in this environment; CI must compile/run the new tests.
