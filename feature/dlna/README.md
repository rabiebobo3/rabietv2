# :feature:dlna

Owns the reusable DLNA protocol runtime: SOAP control transport, endpoint parsing, SSDP discovery, live-stream relay logic, and the screen-scoped control/discovery session. The UI and Activity-coupled bindings remain App-owned and depend inward on this module.

Regression suites live in `tests/unit/features/dlna` and are compiled by this module. Dependencies are limited to `:core` and `:domain`; there is no dependency back to `:app`.
