#!/usr/bin/env bash
set -e
TC=/workspace/.toolchain
SDK=$TC/android-sdk
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34
JDK=$TC/jdk
PROJ=/workspace/project/apk/nova-launcher
OUT=$PROJ/manual-build
export PATH=$JDK/bin:$PATH
export JAVA_HOME=$JDK

rm -rf $OUT
mkdir -p $OUT/res $OUT/gen $OUT/classes $OUT/dex

echo '=== 1) kaynak derleme (aapt2 compile) ==='
$BT/aapt2 compile --dir $PROJ/app/src/main/res -o $OUT/res.zip

echo '=== 2) kaynak baglama + varliklar (aapt2 link) ==='
python3 - <<'PY'
import pathlib
src = pathlib.Path('/workspace/project/apk/nova-launcher/app/src/main/AndroidManifest.xml')
dst = pathlib.Path('/workspace/project/apk/nova-launcher/manual-build/AndroidManifest.xml')
s = src.read_text(encoding='utf-8')
s = s.replace('<manifest xmlns:android="http://schemas.android.com/apk/res/android"', '<manifest package="com.nova.launcher" xmlns:android="http://schemas.android.com/apk/res/android"', 1)
dst.write_text(s, encoding='utf-8')
print('manifest: package niteligi eklendi')
PY
$BT/aapt2 link -o $OUT/base.apk \
  -I $PLATFORM/android.jar \
  --manifest $OUT/AndroidManifest.xml \
  -R $OUT/res.zip \
  -A $PROJ/app/src/main/assets \
  --java $OUT/gen \
  --min-sdk-version 21 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0.0 \
  --auto-add-overlay

echo '=== 3) java derleme (javac) ==='
$JDK/bin/javac -nowarn -source 17 -target 17 \
  -classpath $PLATFORM/android.jar \
  -d $OUT/classes \
  $(find $PROJ/app/src/main/java $OUT/gen -name '*.java')

echo '=== 4) dex (d8) ==='
$BT/d8 --release --min-api 21 --lib $PLATFORM/android.jar \
  --output $OUT/dex $(find $OUT/classes -name '*.class')

echo '=== 5) paketleme ==='
cp $OUT/base.apk $OUT/app.apk
(cd $OUT/dex && zip -q -X $OUT/app.apk classes.dex)
$BT/zipalign -f -p 4 $OUT/app.apk $OUT/app-aligned.apk

echo '=== 6) imzalama (apksigner) ==='
mkdir -p $PROJ/build/outputs
KS=$OUT/debug.keystore
if [ ! -f $KS ]; then
  $JDK/bin/keytool -genkeypair -v -keystore $KS -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname 'CN=Nova Launcher Debug,O=Nova,C=TR' > /dev/null 2>&1
fi
$BT/apksigner sign --ks $KS --ks-pass pass:android --key-pass pass:android \
  --out $PROJ/build/outputs/NovaLauncher.apk $OUT/app-aligned.apk
$BT/apksigner verify --print-certs $PROJ/build/outputs/NovaLauncher.apk | head -3

echo '=== APK HAZIR ==='
ls -la $PROJ/build/outputs/NovaLauncher.apk
$BT/aapt2 dump badging $PROJ/build/outputs/NovaLauncher.apk | head -12