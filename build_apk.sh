#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ANDROID_HOME="${ANDROID_HOME:-/opt/android-sdk}"
BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
PLATFORM_JAR="$ANDROID_HOME/platforms/android-35/android.jar"

SRC_DIR="$PROJECT_DIR/app/src/main/java"
RES_DIR="$PROJECT_DIR/app/src/main/res"
MANIFEST="$PROJECT_DIR/app/src/main/AndroidManifest.xml"

OUT_DIR="$PROJECT_DIR/build"
GEN_DIR="$OUT_DIR/gen"
RES_ZIP="$OUT_DIR/compiled_res.zip"
OBJ_DIR="$OUT_DIR/obj"
DEX_DIR="$OUT_DIR/dex"
KEYSTORE="$OUT_DIR/debug.keystore"
UNSIGNED_APK="$OUT_DIR/DoodleSplash-unsigned.apk"
ALIGNED_APK="$OUT_DIR/DoodleSplash-aligned.apk"
FINAL_APK="$OUT_DIR/DoodleSplash-debug.apk"

rm -rf "$GEN_DIR" "$OBJ_DIR" "$DEX_DIR" "$RES_ZIP" "$UNSIGNED_APK" "$ALIGNED_APK" "$FINAL_APK"
mkdir -p "$GEN_DIR" "$OBJ_DIR" "$DEX_DIR"

echo "1/6 Compiling resources with aapt2..."
"$BUILD_TOOLS/aapt2" compile --dir "$RES_DIR" -o "$RES_ZIP"

echo "2/6 Linking resources and generating R.java..."
"$BUILD_TOOLS/aapt2" link \
    -I "$PLATFORM_JAR" \
    --manifest "$MANIFEST" \
    --java "$GEN_DIR" \
    --min-sdk-version 24 \
    --target-sdk-version 35 \
    -o "$UNSIGNED_APK" \
    "$RES_ZIP"

echo "3/6 Compiling Java sources..."
mapfile -t JAVA_FILES < <(find "$SRC_DIR" "$GEN_DIR" -name "*.java" | sort)
javac \
    --release 11 \
    -Xlint:all,-deprecation,-serial \
    -classpath "$PLATFORM_JAR" \
    -d "$OBJ_DIR" \
    "${JAVA_FILES[@]}"

echo "4/6 Dexing bytecode with d8..."
mapfile -t CLASS_FILES < <(find "$OBJ_DIR" -name "*.class" | sort)
"$BUILD_TOOLS/d8" \
    --lib "$PLATFORM_JAR" \
    --min-api 24 \
    --output "$DEX_DIR" \
    "${CLASS_FILES[@]}"

echo "5/6 Packaging classes.dex and aligning APK..."
(cd "$DEX_DIR" && zip -u "$UNSIGNED_APK" classes.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 "$UNSIGNED_APK" "$ALIGNED_APK"

echo "6/6 Signing debug APK..."
if [[ ! -f "$KEYSTORE" ]]; then
    keytool -genkeypair -v \
        -keystore "$KEYSTORE" \
        -storepass android \
        -alias androiddebugkey \
        -keypass android \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign \
    --ks "$KEYSTORE" \
    --ks-pass pass:android \
    --key-pass pass:android \
    --ks-key-alias androiddebugkey \
    --out "$FINAL_APK" \
    "$ALIGNED_APK"

"$BUILD_TOOLS/apksigner" verify --print-certs "$FINAL_APK" >/dev/null
echo "SUCCESS! Built and signed: $FINAL_APK"
ls -lh "$FINAL_APK"
