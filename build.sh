#!/bin/bash
set -euo pipefail
P=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_SDK_ROOT:-/opt/android-sdk}
BT="$SDK/build-tools/34.0.0"
PLAT="$SDK/platforms/android-35/android.jar"
APP="$P/app"
ASSETS="$APP/assets"
OUT="$P/out"
KS="$P/signing/app.keystore"
[ -f "$KS" ] || KS="$P/app.keystore"
PKG_NAME=$(grep -m1 -o 'package="[^"]*"' "$APP/AndroidManifest.xml" | sed 's/package="//;s/"//')
if [ "$PKG_NAME" != "com.aap.temproot.magic9" ]; then
  echo "APK package name is fixed to com.aap.temproot.magic9; refusing: $PKG_NAME" >&2
  exit 1
fi
ADB_CP=$(printf '%s:' "$P"/libs/adb/*.jar); ADB_CP=${ADB_CP%:}

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/stub" "$OUT/dexapp"

echo "[1] compile Shizuku API stub (compile-time only)"
STUB_SRC=()
while IFS= read -r -d '' f; do STUB_SRC+=("$f"); done < <(find "$P/stub" -name '*.java' -print0)
javac -source 8 -target 8 -nowarn -Xlint:-options \
  -bootclasspath "$PLAT" -d "$OUT/stub" "${STUB_SRC[@]}"

echo "[2] compile app"
APP_SRC=()
while IFS= read -r -d '' f; do APP_SRC+=("$f"); done < <(find "$APP/src" -name '*.java' -print0)
javac -source 8 -target 8 -nowarn -Xlint:-options \
  -bootclasspath "$PLAT" -classpath "$OUT/stub:$ADB_CP" -d "$OUT/classes" \
  "${APP_SRC[@]}"

echo "[3] d8 app classes"
CLASS_FILES=()
while IFS= read -r -d '' f; do CLASS_FILES+=("$f"); done < <(find "$OUT/classes" -name '*.class' -print0)
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --min-api 31 --output "$OUT/dexapp" --lib "$PLAT" \
  "${CLASS_FILES[@]}" "$P"/libs/adb/*.jar

echo "[4] aapt2 compile + link"
aapt2 compile --dir "$APP/res" -o "$OUT/res.zip"
aapt2 link -o "$OUT/base.apk" -I "$PLAT" \
  --manifest "$APP/AndroidManifest.xml" \
  --min-sdk-version 31 --target-sdk-version 34 \
  -R "$OUT/res.zip" \
  -A "$ASSETS" --auto-add-overlay

echo "[5] merge dex + assets"
cd "$OUT"
rm -rf apkdir
unzip -o -q base.apk -d apkdir
cp dexapp/classes.dex apkdir/classes.dex
cp "$P/libs/shizuku-api.dex" apkdir/classes2.dex
cp "$P/libs/shizuku-provider.dex" apkdir/classes3.dex
mkdir -p apkdir/lib/arm64-v8a
cp "$P/libs/adb/libspake2.so" apkdir/lib/arm64-v8a/libspake2.so
cp "$P/libs/adb/libconscrypt_jni.so" apkdir/lib/arm64-v8a/libconscrypt_jni.so
python3 "$P/pack.py" "$OUT/apkdir" "$OUT/unsigned.apk"

echo "[6] zipalign + sign"
zipalign -f 4 unsigned.apk aligned.apk
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias app -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass 123456 -keypass 123456 \
    -dname "CN=AAP-AN00 Root99491" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:123456 --key-pass pass:123456 \
  --out "$OUT/HenryRoot-Magic9.apk" aligned.apk
"$BT/apksigner" verify --verbose "$OUT/HenryRoot-Magic9.apk" | grep -E 'Verifies|Verified using' | head -5
ls -lh "$OUT/HenryRoot-Magic9.apk"
