#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
classes=$(mktemp -d); trap 'rm -rf "$classes"' EXIT
src=app/src/main/java/com/ds/recovery
javac -d "$classes" "$src"/{Carver,Validation,ExtraFormats,RawScan,RecoveryIndex,ScanMetrics,WhatsAppFiles}.java tests/*.java
failed=0
for test in AudioTest ExtraFormatsTest MovTest Mp4Test RiffTest ValidationTest com.ds.recovery.RawScanTest com.ds.recovery.RecoveryIndexTest com.ds.recovery.CancelIndexTest com.ds.recovery.WhatsAppFilesTest EngineRegressionTest GifTest; do
 echo "=== $test ==="
 java -Djava.awt.headless=true -cp "$classes" "$test" || failed=1
done
exit "$failed"
