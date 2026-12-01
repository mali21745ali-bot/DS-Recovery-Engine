# DS Recovery 0.20 — release candidate
Integrated from the original project and overlays 0.2 through 0.19 in numeric order. Version code 20. No new carving algorithm. Existing GitHub workflow intentionally excluded: retain the working .github/workflows/build.yml in your repository. For a fresh repository, restore your known-working workflow before building.

Upload the contents of this ZIP to the repository root (not an enclosing folder). Keep existing workflow and signing configuration. Java 17, Gradle 8.9, Android SDK 35; run `gradle :app:assembleDebug` or the existing GitHub Actions workflow. Debug APK is not a signed production release.

Run `bash tests/run-engine-tests.sh` on a host with JDK 17. See V020-TEST-RESULTS.txt for the actual host test run. Android SDK/Gradle were not available in the preparation environment; APK compilation and device tests remain pending.

Device checklist: install on a spare device; check dashboard, theme and language; deny and grant SAF access; scan a known disk image with known hashes; cancel scanning and exporting; check partial-file cleanup; test WhatsApp media discovery using your own files; test external storage export and low-space handling; verify recovered files open. Do not test on irreplaceable data. Use a separate destination and read-only source image. Root access is optional and device dependent; encrypted/TRIMmed or fragmented data may be unrecoverable. Accessible file inventory is not deleted-file recovery. No encrypted WhatsApp message decryption. No comprehensive security audit or production readiness claim.
