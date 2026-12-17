# Reconstructed Rabie23 source and verification build

Source reconstructed from Rabie23.zip; not a byte-identical recovery of the lost original source. Source commit: `47aa1366a7911b524f253ca91f6d7467a5d34e74` on `recovery/rabie23-source`. See RECOVERY-AR.md inside the source ZIP for build details, excluded configuration and limitations. The original user's existing APK is unchanged.

Debug build succeeded after skipping two architecture checks; unit tests do not compile. Reconstructed APK is not yet tested on a device. A dexdump comparison excluding debug position information and file offsets shows identical disassembly for the nine different DEX files; the other ten DEX files are byte-identical. This is not proof of source identity or complete behavioral equivalence.
