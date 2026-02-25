# Build script for Vercel Desktop (Unofficial) - Windows
# Produces: Maven package + optional jpackage app-image with .ico icon

param(
    [switch]$SkipJpackage  # Set to only run Maven (no jpackage)
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$IconDir = Join-Path $ProjectRoot "src\main\resources\icons"
$IconIco = Join-Path $IconDir "app.ico"

# Resolve icon: prefer resources/icons, then project root
if (-not (Test-Path $IconIco)) {
    $IconIco = Join-Path $ProjectRoot "app.ico"
}
if (-not (Test-Path $IconIco)) {
    $IconIco = Join-Path $ProjectRoot "icon.ico"
}

Write-Host "Vercel Desktop (Unofficial) - Windows build" -ForegroundColor Cyan
Write-Host ""

Set-Location $ProjectRoot

# Step 1: Maven package (includes shaded fat JAR)
Write-Host "Step 1: Maven clean package..." -ForegroundColor Yellow
& mvn clean package -q
if ($LASTEXITCODE -ne 0) {
    Write-Host "Maven build failed." -ForegroundColor Red
    exit 1
}

$ShadedJar = Join-Path $ProjectRoot "target\vercel-desktop-unofficial-1.0.0-SNAPSHOT-shaded.jar"
if (-not (Test-Path $ShadedJar)) {
    Write-Host "Shaded JAR not found. Check maven-shade-plugin output." -ForegroundColor Red
    exit 1
}
Write-Host "Built: $ShadedJar" -ForegroundColor Green
Write-Host ""

if ($SkipJpackage) {
    Write-Host "Skipping jpackage (use without -SkipJpackage to create app-image)." -ForegroundColor Gray
    exit 0
}

# Step 2: jpackage app-image (portable, with icon)
$DestDir = Join-Path $ProjectRoot "target\dist"
$TempDir = "C:\jpt"
if (Test-Path $DestDir) { Remove-Item -Path $DestDir -Recurse -Force -ErrorAction SilentlyContinue }
if (Test-Path $TempDir) { Remove-Item -Path $TempDir -Recurse -Force -ErrorAction SilentlyContinue }

$InputDir = Join-Path $ProjectRoot "target\jpackage-input"
if (Test-Path $InputDir) { Remove-Item -Path $InputDir -Recurse -Force -ErrorAction SilentlyContinue }
New-Item -ItemType Directory -Path $InputDir -Force | Out-Null
Copy-Item -Path $ShadedJar -Destination $InputDir -Force

$jpackageArgs = @(
    "--input", $InputDir,
    "--name", "Vercel Desktop",
    "--main-jar", (Split-Path -Leaf $ShadedJar),
    "--main-class", "com.vercel.desktop.VercelDesktopApp",
    "--type", "app-image",
    "--dest", $DestDir,
    "--temp", $TempDir,
    "--vendor", "Unofficial",
    "--app-version", "1.0.0",
    "--java-options", "--add-opens=java.desktop/java.awt.peer=ALL-UNNAMED",
    "--java-options", "--add-opens=java.desktop/sun.awt=ALL-UNNAMED",
    "--java-options", "--add-opens=java.desktop/sun.lwawt=ALL-UNNAMED"
)

if (Test-Path $IconIco) {
    Write-Host "Using icon: $IconIco" -ForegroundColor Gray
    $jpackageArgs += "--icon", $IconIco
} else {
    Write-Host "No app.ico found. Place icon at: src\main\resources\icons\app.ico" -ForegroundColor Yellow
}

Write-Host "Step 2: jpackage app-image..." -ForegroundColor Yellow
& jpackage $jpackageArgs
if ($LASTEXITCODE -ne 0) {
    Write-Host "jpackage failed. Ensure JDK 14+ is in PATH." -ForegroundColor Red
    if (Test-Path $TempDir) { Remove-Item -Path $TempDir -Recurse -Force -ErrorAction SilentlyContinue }
    if (Test-Path $InputDir) { Remove-Item -Path $InputDir -Recurse -Force -ErrorAction SilentlyContinue }
    exit 1
}

if (Test-Path $TempDir) { Remove-Item -Path $TempDir -Recurse -Force -ErrorAction SilentlyContinue }
if (Test-Path $InputDir) { Remove-Item -Path $InputDir -Recurse -Force -ErrorAction SilentlyContinue }

Write-Host ""
Write-Host "Build successful." -ForegroundColor Green
Write-Host "Output: target\dist\Vercel Desktop\" -ForegroundColor Green
Write-Host "Run: target\dist\Vercel Desktop\Vercel Desktop.exe" -ForegroundColor Gray
Write-Host "Note: First run may download JCEF natives into the app directory." -ForegroundColor Gray
