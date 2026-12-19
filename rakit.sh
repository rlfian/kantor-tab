#!/bin/bash
# Merakit APK tanpa Gradle. ./rakit.sh = versi pakai, ./rakit.sh uji = bisa diperiksa lewat chrome://inspect
set -e; cd "$(dirname "$0")"
S="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}"; BT="$S/build-tools/36.0.0"; AJ="$(cygpath -m "$S/platforms/android-36/android.jar")"; export MSYS_NO_PATHCONV=1
rm -rf hasil/kerja; mkdir -p hasil/kerja/kelas; W=hasil/kerja; [ "$1" = uji ] && D=--debug-mode || D=
"$BT/aapt2.exe" compile --dir res -o $W/res.zip
"$BT/aapt2.exe" link $D -o $W/a.apk --manifest AndroidManifest.xml -I "$AJ" -A aset $W/res.zip
javac -nowarn --release 11 -encoding UTF-8 -classpath "$AJ" -d $W/kelas $(find src -name '*.java')
java -cp "$(cygpath -m "$BT/lib/d8.jar")" com.android.tools.r8.D8 --release --min-api 29 --lib "$AJ" --output $W $(find $W/kelas -name '*.class')
python -c "import zipfile;z=zipfile.ZipFile('hasil/kerja/a.apk','a',zipfile.ZIP_DEFLATED);z.write('hasil/kerja/classes.dex','classes.dex');z.close()"
"$BT/zipalign.exe" -f 4 $W/a.apk $W/b.apk
K="$(cygpath -m "$HOME/.android/debug.keystore")" # kunci debug, hanya untuk pemasangan sendiri
java -jar "$(cygpath -m "$BT/lib/apksigner.jar")" sign --ks "$K" --ks-pass pass:android --ks-key-alias androiddebugkey --out hasil/kantor-tab.apk $W/b.apk
java -jar "$(cygpath -m "$BT/lib/apksigner.jar")" verify hasil/kantor-tab.apk; rm -rf $W; ls -la hasil
