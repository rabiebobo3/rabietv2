# Feature Guide UI

`:feature:guide` owns the Android presentation component `PremiumMatchRow152` and its drawable resource. The row uses the pure `MatchRowFormatter191` Domain policy. App composes this module from Home; the module has no dependency on App or its generated resources.

Prayer/location screens remain host-bound in `:app` because they use Activity, Android location, and application integrations; they are not represented as extracted into this library.
