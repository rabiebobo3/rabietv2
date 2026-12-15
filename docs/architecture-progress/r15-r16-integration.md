# R15/R16 selective integration (in progress)

Base: dbb1613f6a0c4f180e1b80fdedaec93f79afda71, branch work/ultimate-completion-191. This branch is independent and preserves original history.

Integrated source: Settings domain session and SharedPreferences adapter with selected existing-key consumers, preserving preference namespaces and types. Single-key access uses direct typed operations to avoid loading all settings on hot paths. M3U episode, failover replay and rescue matching policies moved to Domain, with existing call sites and unit test sources. The invalid literal import line in R16 was fixed. Existing server functions were not replaced wholesale. Cast/DLNA unchanged.

Not yet integrated: R15 graph split and feature session ownership, download lifecycle/policy relocation, DLNA stored-target wiring, complete settings consumer wiring, and Stalker live group UI/progressive pagination/separate cache. Android/device functionality and build results are not claimed by this document; consult test logs. Never replace the base with R16 wholesale due to divergent source activation leases and our R13 integration.
