# DS Recovery V2.0 Final — integration candidate
Android versionName 2.0.9, versionCode 31. All V2.0.8 source modules retained.

Changes: CI runs Java and native host regression tests before assembling the debug APK; named APK artifact; restored mixed-format carving regression using structurally valid fixtures (old fixture expected invalid files to pass). No validation rules weakened.

Host verification: 19 Java test programs and one JNI test passed. See V2-FINAL-TEST-RESULTS.txt. Android SDK/Gradle unavailable locally; APK build and device tests not performed. GitHub Actions workflow must pass before installation. This is not a production-certified release.

Limits: FAT32/exFAT contiguous candidates only; exFAT has no dedicated regression test. EXT4 limited extent trees; F2FS metadata analysis only. SQLite ASCII remnants and structural WAL analysis only; no encrypted chat recovery. Android media remux is not bundled FFmpeg. Android storage permissions, encryption, TRIM and overwritten blocks limit recovery. Use only authorized source images; do not write recovered data onto source storage. 

Build: upload extracted project including .github to repository, run Build Android APK workflow, download DS-Recovery-V2.0-Final-debug artifact. Test on spare device with known fixtures before using real data.
