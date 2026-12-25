#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$ROOT_DIR/build/classes"
DIST_DIR="$ROOT_DIR/dist"
JAR_NAME="HairMod_Jar1.0.jar"
JAD_NAME="HairMod_Jar1.0.jad"
JAR_PATH="$DIST_DIR/$JAR_NAME"
JAD_PATH="$DIST_DIR/$JAD_NAME"

rm -rf "$BUILD_DIR" "$DIST_DIR"
mkdir -p "$BUILD_DIR" "$DIST_DIR"

echo "[1/3] Compiling Java sources (target Java 8 bytecode for J2ME)..."
SOURCES_LIST="$ROOT_DIR/build/sources.txt"
find "$ROOT_DIR/src" -name '*.java' | sort > "$SOURCES_LIST"

javac \
  -source 1.8 -target 1.8 \
  -encoding UTF-8 \
  -Xlint:-options \
  -cp "$ROOT_DIR/lib/midp_2.1.jar:$ROOT_DIR/lib/cldc_1.1.jar" \
  -d "$BUILD_DIR" \
  "@$SOURCES_LIST"

echo "[2/3] Copying J2ME resources..."
cp "$ROOT_DIR/icon.png" "$BUILD_DIR/"
cp "$ROOT_DIR/login_codes_generated.txt" "$BUILD_DIR/"
cp -R "$ROOT_DIR/myfont" "$BUILD_DIR/"
cp -R "$ROOT_DIR/mymap" "$BUILD_DIR/"
cp -R "$ROOT_DIR/x1" "$BUILD_DIR/"

echo "[3/3] Packaging $JAR_NAME and $JAD_NAME..."
jar cfm "$JAR_PATH" "$ROOT_DIR/META-INF/MANIFEST.MF" -C "$BUILD_DIR" .

JAR_SIZE="$(wc -c < "$JAR_PATH" | tr -d '[:space:]')"
cat > "$JAD_PATH" <<EOF
MIDlet-1: DragonBoy,/icon.png,main.GameMidlet
MIDlet-Jar-Size: $JAR_SIZE
MIDlet-Jar-URL: $JAR_NAME
MIDlet-Name: DragonBoy
MIDlet-Vendor: Team
MIDlet-Version: 2.5.2
MicroEdition-Configuration: CLDC-1.1
MicroEdition-Profile: MIDP-2.0
EOF

echo "Done: $JAR_PATH ($JAR_SIZE bytes)"
echo "      $JAD_PATH"
