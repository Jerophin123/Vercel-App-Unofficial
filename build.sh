#!/usr/bin/env bash
# Build script for Vercel Desktop (Unofficial) - Linux / macOS
# Produces: Maven package + optional jpackage app-image with .png icon

set -e
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_ROOT"

ICON_DIR="$PROJECT_ROOT/src/main/resources/icons"
ICON_PNG="$ICON_DIR/app.png"
SKIP_JPACKAGE=false

for arg in "$@"; do
  case "$arg" in
    --skip-jpackage) SKIP_JPACKAGE=true ;;
  esac
done

# Resolve icon: prefer resources/icons, then project root
if [ ! -f "$ICON_PNG" ]; then
  ICON_PNG="$PROJECT_ROOT/app.png"
fi
if [ ! -f "$ICON_PNG" ]; then
  ICON_PNG="$PROJECT_ROOT/icon.png"
fi

echo "Vercel Desktop (Unofficial) - Build (Linux/macOS)"
echo ""

# Step 1: Maven package (includes shaded fat JAR)
echo "Step 1: Maven clean package..."
mvn clean package -q
SHADED_JAR="$PROJECT_ROOT/target/vercel-desktop-unofficial-1.0.0-SNAPSHOT-shaded.jar"
if [ ! -f "$SHADED_JAR" ]; then
  echo "Shaded JAR not found. Check maven-shade-plugin output."
  exit 1
fi
echo "Built: $SHADED_JAR"
echo ""

if [ "$SKIP_JPACKAGE" = true ]; then
  echo "Skipping jpackage (omit --skip-jpackage to create app-image)."
  exit 0
fi

# Step 2: jpackage app-image
DEST_DIR="$PROJECT_ROOT/target/dist"
TEMP_DIR="/tmp/jpackage-vercel"
INPUT_DIR="$PROJECT_ROOT/target/jpackage-input"
rm -rf "$DEST_DIR" "$TEMP_DIR" "$INPUT_DIR"
mkdir -p "$INPUT_DIR"
cp "$SHADED_JAR" "$INPUT_DIR/"

JPACKAGE_ARGS=(
  --input "$INPUT_DIR"
  --name "Vercel Desktop"
  --main-jar "$(basename "$SHADED_JAR")"
  --main-class "com.vercel.desktop.VercelDesktopApp"
  --type app-image
  --dest "$DEST_DIR"
  --temp "$TEMP_DIR"
  --vendor "Unofficial"
  --app-version "1.0.0"
  --java-options "--add-opens=java.desktop/java.awt.peer=ALL-UNNAMED"
  --java-options "--add-opens=java.desktop/sun.awt=ALL-UNNAMED"
  --java-options "--add-opens=java.desktop/sun.lwawt=ALL-UNNAMED"
)

# macOS extra opens
if [[ "$(uname -s)" == "Darwin" ]]; then
  JPACKAGE_ARGS+=(--java-options "--add-opens=java.desktop/sun.lwawt.macosx=ALL-UNNAMED")
fi

if [ -f "$ICON_PNG" ]; then
  echo "Using icon: $ICON_PNG"
  JPACKAGE_ARGS+=(--icon "$ICON_PNG")
else
  echo "No app.png found. Place icon at: src/main/resources/icons/app.png"
fi

echo "Step 2: jpackage app-image..."
jpackage "${JPACKAGE_ARGS[@]}"
rm -rf "$TEMP_DIR" "$INPUT_DIR"

echo ""
echo "Build successful."
echo "Output: target/dist/Vercel Desktop/"
echo "Run: target/dist/Vercel Desktop/Vercel Desktop (or .app on macOS)"
echo "Note: First run may download JCEF natives into the app directory."
