#!/bin/bash
set -euo pipefail
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
AB="$HOME/workspace/android-build"
JDK="$AB/jdk"
SDK="$AB/sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
export JAVA_HOME="$JDK"
export PATH="$JDK/bin:$PATH"
OUT="$APP_DIR/build"
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/res-compiled"

echo "== javac =="
"$JDK/bin/javac" -encoding UTF-8 -source 8 -target 8 -nowarn \
  -bootclasspath "$ANDROID_JAR" \
  -d "$OUT/classes" \
  $(find "$APP_DIR/src" -name '*.java')

echo "== d8 =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

echo "== stage fighter GLBs (D6: single copy in ../assets/fighters) =="
FIGHTERS="$APP_DIR/../assets/fighters"
mkdir -p "$OUT/assets-staged"
for g in kairo.glb vexa.glb bram.glb sola.glb nyx.glb orin.glb; do
  if [ ! -f "$FIGHTERS/$g" ]; then
    echo "ERROR: $FIGHTERS/$g missing — build from the repo tree, GLBs live in assets/fighters/ (D6 dedupe)" >&2
    exit 1
  fi
  cp "$FIGHTERS/$g" "$OUT/assets-staged/$g"
done

echo "== aapt2 compile/link =="
"$BT/aapt2" compile --dir "$APP_DIR/res" -o "$OUT/res-compiled/res.zip"
"$BT/aapt2" link -I "$ANDROID_JAR" \
  --manifest "$APP_DIR/AndroidManifest.xml" \
  --min-sdk-version 26 --target-sdk-version 34 \
  -A "$OUT/assets-staged" \
  -o "$OUT/unsigned.apk" "$OUT/res-compiled/res.zip"

echo "== add dex =="
python3 - "$OUT/unsigned.apk" "$OUT/dex/classes.dex" <<'EOF'
import sys, zipfile
apk, dex = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(apk, 'a', zipfile.ZIP_DEFLATED) as z:
    z.write(dex, 'classes.dex')
print('dex added')
EOF

echo "== zipalign + sign (debug key) =="
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
KS="$APP_DIR/debug.keystore"
if [ ! -f "$KS" ]; then
  "$JDK/bin/keytool" -genkeypair -keystore "$KS" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Tabletop AR Fighter Dev,O=Tor,C=US"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --out "$OUT/tabletop-ar-fighter.apk" "$OUT/aligned.apk"

echo "== verify =="
"$BT/apksigner" verify --verbose --print-certs "$OUT/tabletop-ar-fighter.apk" | head -12
"$BT/aapt" dump badging "$OUT/tabletop-ar-fighter.apk" | head -8
ls -l "$OUT/tabletop-ar-fighter.apk"
sha256sum "$OUT/tabletop-ar-fighter.apk"
