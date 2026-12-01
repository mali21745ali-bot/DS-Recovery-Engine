#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
classes=$(mktemp -d); trap 'rm -rf "$classes"' EXIT
src=app/src/main/java/com/ds/recovery
javac -d "$classes" "$src"/{Carver,Validation,ExtraFormats,RawScan,RecoveryIndex,ScanMetrics,WhatsAppFiles,NativeScanner,FatRecovery,ExfatRecovery,Ext4Recovery,F2fsAnalysis,SqliteRecovery,WalAnalysis}.java tests/*.java
failed=0
for test in CarverTest AudioTest ExtraFormatsTest MovTest Mp4Test RiffTest ValidationTest com.ds.recovery.RawScanTest com.ds.recovery.RecoveryIndexTest com.ds.recovery.CancelIndexTest com.ds.recovery.WhatsAppFilesTest EngineRegressionTest GifTest com.ds.recovery.FatRecoveryTest com.ds.recovery.Ext4RecoveryTest com.ds.recovery.F2fsAnalysisTest com.ds.recovery.FragmentTest com.ds.recovery.SqliteRecoveryTest com.ds.recovery.WalAnalysisTest; do
 echo "=== $test ==="
 java -Djava.awt.headless=true -cp "$classes" "$test" || failed=1
done
exit "$failed"
