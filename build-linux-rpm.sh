#!/usr/bin/env bash
# Build Vercel Desktop (Unofficial) Linux RPM package
# Produces: .rpm for Red Hat/Fedora/CentOS (rpm -i)

set -e
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_ROOT"

if ! command -v rpmbuild &> /dev/null; then
  echo "Error: rpmbuild is not installed."
  echo "Install with: sudo yum install rpm-build  OR  sudo dnf install rpm-build"
  exit 1
fi

ICON_DIR="$PROJECT_ROOT/src/main/resources/icons"
ICON_PNG="$ICON_DIR/app.png"
[ -f "$ICON_PNG" ] || ICON_PNG="$PROJECT_ROOT/app.png"
[ -f "$ICON_PNG" ] || ICON_PNG="$PROJECT_ROOT/icon.png"

echo "Vercel Desktop (Unofficial) - Linux RPM build"
echo ""

echo "Step 1: Maven clean package..."
mvn clean package -q
SHADED_JAR="$PROJECT_ROOT/target/vercel-desktop-unofficial-1.0.0-SNAPSHOT-shaded.jar"
if [ ! -f "$SHADED_JAR" ]; then
  echo "Error: JAR file not found at $SHADED_JAR"
  exit 1
fi
echo "Built: $SHADED_JAR"
echo ""

DEST_DIR="$PROJECT_ROOT/target/dist"
TEMP_DIR="/tmp/jpackage-vercel-rpm"
INPUT_DIR="$PROJECT_ROOT/target/jpackage-input"
rm -rf "$DEST_DIR" "$TEMP_DIR" "$INPUT_DIR"
mkdir -p "$INPUT_DIR"
cp "$SHADED_JAR" "$INPUT_DIR/"

JPACKAGE_ARGS=(
  --input "$INPUT_DIR"
  --name "Vercel Desktop"
  --main-jar "$(basename "$SHADED_JAR")"
  --main-class "com.vercel.desktop.VercelDesktopApp"
  --type rpm
  --dest "$DEST_DIR"
  --temp "$TEMP_DIR"
  --vendor "Unofficial"
  --app-version "1.0.0"
  --java-options "--add-opens=java.desktop/java.awt.peer=ALL-UNNAMED"
  --java-options "--add-opens=java.desktop/sun.awt=ALL-UNNAMED"
  --java-options "--add-opens=java.desktop/sun.lwawt=ALL-UNNAMED"
)

if [ -f "$ICON_PNG" ]; then
  echo "Using icon: $ICON_PNG"
  JPACKAGE_ARGS+=(--icon "$ICON_PNG")
else
  echo "No app.png or icon.png found. Place icon at: src/main/resources/icons/"
fi

echo "Step 2: jpackage (rpm)..."
jpackage "${JPACKAGE_ARGS[@]}"
rm -rf "$TEMP_DIR" "$INPUT_DIR"

echo ""
echo "Build successful."
echo "RPM: target/dist/vercel-desktop-1.0.0-1.x86_64.rpm (name may vary)"
echo "Install: sudo rpm -i target/dist/vercel-desktop-1.0.0-1.x86_64.rpm"
echo "Note: First run may download JCEF natives."
