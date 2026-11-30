V0.7 incremental patch for V0.6 (with V0.5 engine installed).
Replace the files at their existing paths. Do not replace build.yml.
Adds conservative JPEG marker and PDF startxref validation before export.
These checks do not repair missing bytes or prove that files are playable or deleted.
Known limitations: JPEG embedded thumbnails and PDF incremental updates can cause missed candidates; scanner processes one candidate at a time; no fragmented file reconstruction or raw Android partition access.
Desktop tests: javac -d classes app/src/main/java/com/ds/recovery/{Carver,Validation,WhatsAppFiles}.java tests/*.java
Run ValidationTest, AudioTest, MovTest, Mp4Test, RiffTest and com.ds.recovery.WhatsAppFilesTest with java -cp classes.
Android build and device tests not performed.
