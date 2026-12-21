# Playback feature

`:feature:playback` owns one `PlaybackFeatureSession191` per Main-screen instance. The session composes the Domain player/command owners with Nova, recovery, smart playback, link-cache, and playback-resource state. `:playback` owns reusable Media3 adapters and shared runtime primitives; App retains Activity/View bindings and creates the feature session in its composition root. The regression test asserts isolated owners across screens and the same Player owner shared by Nova and playback resources within a screen, preserving the mini/full-player handoff design.
