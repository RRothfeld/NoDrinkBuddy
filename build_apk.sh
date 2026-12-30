#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK_DIR="${ANDROID_HOME:-/opt/android-sdk}"
BUILD_TOOLS="$SDK_DIR/build-tools/35.0.0"
ANDROID_JAR="$SDK_DIR/platforms/android-35/android.jar"

VERSION_CODE=9
VERSION_NAME="1.5.0"

BUILD_DIR="$PROJECT_DIR/build"
GEN_DIR="$BUILD_DIR/gen"
OBJ_DIR="$BUILD_DIR/classes"
DEX_DIR="$BUILD_DIR/dex"
RES_ZIP="$BUILD_DIR/res.zip"
UNSIGNED_APK="$BUILD_DIR/app-unsigned.apk"
ALIGNED_APK="$BUILD_DIR/app-aligned.apk"
FINAL_APK="$PROJECT_DIR/dist/No-Drink-Buddy-v${VERSION_NAME}.apk"
KEYSTORE="${NDB_KEYSTORE:-$PROJECT_DIR/signing/no-drink-buddy-release.jks}"
KEY_ALIAS="${NDB_KEY_ALIAS:-nodrinkbuddy}"
STORE_PASS="${NDB_STORE_PASS:-}"
KEY_PASS="${NDB_KEY_PASS:-$STORE_PASS}"

if [[ ! -f "$KEYSTORE" ]]; then
  echo "ERROR: Keystore not found at $KEYSTORE" >&2
  echo "Create one first (see README.md) or set NDB_KEYSTORE=/path/to/keystore.jks" >&2
  exit 1
fi

if [[ -z "$STORE_PASS" ]]; then
  echo "ERROR: NDB_STORE_PASS environment variable is required to sign the APK." >&2
  echo "Example: NDB_STORE_PASS=\"<password>\" ./build_apk.sh" >&2
  exit 1
fi

rm -rf "$BUILD_DIR"
mkdir -p "$GEN_DIR" "$OBJ_DIR" "$DEX_DIR" "$PROJECT_DIR/dist" "$BUILD_DIR/test-classes"

echo "[1/7] Running domain unit tests..."
javac --release 11 -cp "$ANDROID_JAR" -d "$BUILD_DIR/test-classes" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/data/DrinkCategory.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/data/Models.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/data/CsvExporter.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/data/CsvImporter.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/domain/DiaryStatsCalculator.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/domain/BuddyOrderHelper.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/domain/QuickAmountHelper.java" \
  "$PROJECT_DIR/src/main/java/de/nodrinkbuddy/app/domain/ReminderScheduleCalculator.java" \
  "$PROJECT_DIR/src/test/java/de/nodrinkbuddy/app/DomainTests.java"
java -cp "$BUILD_DIR/test-classes:$ANDROID_JAR" de.nodrinkbuddy.app.DomainTests

echo "[2/7] Compiling Android resources with aapt2..."
"$BUILD_TOOLS/aapt2" compile --dir "$PROJECT_DIR/res" -o "$RES_ZIP"

echo "[3/7] Linking resources and manifest..."
"$BUILD_TOOLS/aapt2" link \
  -o "$UNSIGNED_APK" \
  -I "$ANDROID_JAR" \
  --manifest "$PROJECT_DIR/AndroidManifest.xml" \
  --java "$GEN_DIR" \
  --min-sdk-version 26 \
  --target-sdk-version 35 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  "$RES_ZIP"

echo "[4/7] Compiling Java sources..."
mapfile -t JAVA_SOURCES < <(find "$PROJECT_DIR/src/main/java" "$GEN_DIR" -name "*.java" | sort)
javac --release 11 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$OBJ_DIR" "${JAVA_SOURCES[@]}"

echo "[5/7] Converting bytecode to DEX with d8..."
mapfile -t CLASS_FILES < <(find "$OBJ_DIR" -name "*.class" | sort)
"$BUILD_TOOLS/d8" \
  --release \
  --min-api 26 \
  --lib "$ANDROID_JAR" \
  --output "$DEX_DIR" \
  "${CLASS_FILES[@]}"

echo "[6/7] Packaging classes.dex and aligning APK..."
(cd "$DEX_DIR" && jar uf "$UNSIGNED_APK" classes.dex)
"$BUILD_TOOLS/zipalign" -p -f 4 "$UNSIGNED_APK" "$ALIGNED_APK"

echo "[7/7] Signing release APK (v2 + v3)..."
"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$STORE_PASS" \
  --key-pass "pass:$KEY_PASS" \
  --v1-signing-enabled true \
  --v2-signing-enabled true \
  --v3-signing-enabled true \
  --out "$FINAL_APK" \
  "$ALIGNED_APK"

if [[ -n "${NDB_COPY_DIR:-}" ]]; then
  mkdir -p "$NDB_COPY_DIR"
  cp "$FINAL_APK" "$NDB_COPY_DIR/No-Drink-Buddy-v${VERSION_NAME}.apk"
fi
echo "SUCCESS: Signed release APK created at $FINAL_APK"
