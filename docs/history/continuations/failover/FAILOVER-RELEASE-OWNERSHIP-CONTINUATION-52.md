# Failover release ownership — continuation 52

A production race was fixed in `MainFailoverExecution191.failoverTo`: a stale activation exception could previously clear the shared `failover.busy` flag after a newer failover or user-selected playback had taken ownership.

The catch now performs the release under the issuing playback generation. A started failover uses `FailoverPlaybackAdapter191.finishIfCurrent`; a failure before the failover lease is created uses `PlaybackCommandOwner191.deliverIfGeneration` with the generation captured at entry. This makes validation and mutation atomic relative to playback command advancement.

The domain adapter exposes `finishIfCurrent` as the explicit release operation. Domain tests cover stale-vs-current release and concurrent selection. Standalone Kotlin harness evidence is in `docs/evidence/continuation-52-failover-release-ownership/`.

This is one completed production correction, not completion of the entire requested re-engineering scope.
