# DS Recovery 1.0 — final source package (device validation pending)
Version name 1.0, version code 21. Integrated V0.20 baseline; no new recovery algorithm. Host regression suite rerun successfully; see V100-TEST-RESULTS.txt. Android compilation and real-device testing not performed. This is not a production-certified release.

Upload contents to the existing repository root. Preserve .github/workflows/build.yml and any existing signing configuration. Existing workflow builds a debug APK, not a production APK. Java 17, Gradle 8.9, SDK 35. Run bash tests/run-engine-tests.sh for host regression tests. Run gradle :app:assembleDebug for Android compilation.

Before distributing: install on a spare Android device, test permissions granted and denied, scan a known read-only disk image, compare recovered hashes, test cancellation and export to separate storage, verify WhatsApp media discovery, preview files, test low storage and theme/language switching. Test upgrade with the same signing key. For production configure your own private signing key outside the repository and verify the signed APK; never commit passwords or keystores. No comprehensive security audit performed.

Accessible files are not necessarily deleted files. Modern encryption, TRIM, fragmentation and overwriting limit recovery. Root RAW scanning is device dependent; do not root a device containing irreplaceable data. No encrypted WhatsApp chat decryption. Prefer read-only images and separate export destinations.
