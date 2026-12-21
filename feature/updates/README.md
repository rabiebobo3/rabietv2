# Updates feature state

`:feature:updates` owns Android-free per-screen update state and the typed login continuation. Android-window bindings and update UI/download flows remain in `:app`, where they integrate host APIs, Firebase, and resources. The module is pure Kotlin/JVM and depends on no App code; regression tests live beside this owner under `tests/unit/features/updates`.
