# Live feature ownership

The live feature currently composes the shared catalogue screen with M3U, Xtream and Stalker source adapters. Protocol request/response implementations remain in `features/sources/{m3u,xtream,stalker}` and pure live-selection/recovery policies remain in `domain`; those shared owners are not copied into this package. Live-specific presentation and orchestration should move here only when it can do so without duplicating cross-source catalogue state.
