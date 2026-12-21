# Feature Guide UI

`:feature:guide` owns the Android presentation component `PremiumMatchRow152` and its drawable resource. The row uses the pure `MatchRowFormatter191` Domain policy. App composes this module from Home; the module has no dependency on App or its generated resources.

Prayer/location orchestration remains host-bound in `:app` because it uses Android location, media, preferences, and network integrations. The independently testable Arabic-city matching and weather-code presentation policy is owned by this module and covered by JVM unit tests. App retains a compatibility adapter for the existing city picker and delegates the policy calls to Guide.
