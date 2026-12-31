# Movies feature ownership

Movie browsing is currently a shared catalogue mode fed by M3U, Xtream and Stalker. Provider-specific movie parsing stays with each source adapter; common ordering, search and catalogue state stay in `features/catalogue` and `domain/catalogue`. This package records the intended feature boundary without duplicating those cross-protocol owners.
