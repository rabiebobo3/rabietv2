# Debug comparison builds

- `Rabie23-Compare-debug.apk`: experimental Rabie23-derived build with application ID `com.rabie.tv2.compare23`. Original Rabie23 did not compile, so source repairs were applied and two architecture checks were skipped to build it. App JVM tests did not compile. No actual device/provider test has been performed.
- `RabieTV-b33e521-debug.apk`: Debug build from commit `b33e521083d0a3088ea0d73b1a2d88f4931eec48`, application ID `com.rabie.tv2`. Installing it over an existing app requires matching package/signature and compatible version.

Both APKs are debug, signed locally. The comparison build uses adapted Firebase metadata, not a separately registered Firebase client: login and other services may fail, and remote cloud data may be shared. Local Android data is separate. Never assume a downloaded test build is production-ready.

SHA-256:
- Rabie23-Compare-debug.apk: fb156f3004ef344eae1f977215e0e0511f732a8d2197edf798c99fa31075e0da
- RabieTV-b33e521-debug.apk: 22fc79ea6911e85bcc70ad4dca1c7a7d7ff5b9990d617ca829fa461142018f13
