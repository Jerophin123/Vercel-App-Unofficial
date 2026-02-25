# PowerShell script to build Vercel Desktop (Unofficial) Windows executable
Write-Host "Vercel Desktop (Unofficial) - Windows build" -ForegroundColor Cyan
Write-Host ""

$projectRoot = (Get-Location).Path
$shadedJar = Join-Path $projectRoot "target\vercel-desktop-unofficial-1.0.0-SNAPSHOT-shaded.jar"

# Step 1: Clean up target folder if it exists
Write-Host "Step 0: Cleaning up previous build..." -ForegroundColor Gray
if (Test-Path "target") {
    Write-Host "Removing target folder..." -ForegroundColor Gray
    $maxRetries = 3
    $retryCount = 0
    $deleted = $false
    while ($retryCount -lt $maxRetries -and -not $deleted) {
        try {
            Remove-Item -Path "target" -Recurse -Force -ErrorAction Stop
            $deleted = $true
            Write-Host "Target folder removed successfully." -ForegroundColor Green
        } catch {
            $retryCount++
            if ($retryCount -lt $maxRetries) {
                Write-Host "Retry ${retryCount}/${maxRetries}: Waiting before retry..." -ForegroundColor Yellow
                Start-Sleep -Seconds 2
            } else {
                Write-Host "Warning: Could not fully remove target folder. Continuing anyway..." -ForegroundColor Yellow
            }
        }
    }
}
Write-Host ""

# Step 2: Build the shaded JAR
Write-Host "Step 1: Building with Maven (shaded JAR)..." -ForegroundColor Yellow
& mvn clean package -q

if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

if (-not (Test-Path $shadedJar)) {
    Write-Host "Error: JAR file not found at $shadedJar" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host "Built: $shadedJar" -ForegroundColor Green
Write-Host ""

# Step 3: jpackage
Write-Host "Step 2: Creating Windows app-image with jpackage..." -ForegroundColor Yellow
$shortTempDir = "C:\jpt"
$shortDestDir = "target\dist"
$destDir = Join-Path $projectRoot $shortDestDir
$tempInputDir = Join-Path $projectRoot "target\jpackage-input"

if (Test-Path $shortDestDir) {
    Remove-Item -Path $shortDestDir -Recurse -Force -ErrorAction SilentlyContinue
}
if (Test-Path $shortTempDir) {
    Remove-Item -Path $shortTempDir -Recurse -Force -ErrorAction SilentlyContinue
}
if (Test-Path $tempInputDir) {
    Remove-Item -Path $tempInputDir -Recurse -Force -ErrorAction SilentlyContinue
}
New-Item -ItemType Directory -Path $tempInputDir -Force | Out-Null
Copy-Item -Path $shadedJar -Destination $tempInputDir -Force

# Icon: prefer src\main\resources\icons\app.ico
$iconFile = Join-Path $projectRoot "src\main\resources\icons\app.ico"
if (-not (Test-Path $iconFile)) {
    $iconFile = Join-Path $projectRoot "app.ico"
}
if (-not (Test-Path $iconFile)) {
    $iconFile = Join-Path $projectRoot "icon.ico"
}

$jpackageArgs = @(
    "--input", $tempInputDir,
    "--name", "Vercel Desktop",
    "--main-jar", "vercel-desktop-unofficial-1.0.0-SNAPSHOT-shaded.jar",
    "--main-class", "com.vercel.desktop.VercelDesktopApp",
    "--type", "app-image",
    "--dest", $destDir,
    "--temp", $shortTempDir,
    "--vendor", "Unofficial",
    "--app-version", "1.0.0",
    "--java-options", "--add-opens=java.desktop/java.awt.peer=ALL-UNNAMED",
    "--java-options", "--add-opens=java.desktop/sun.awt=ALL-UNNAMED",
    "--java-options", "--add-opens=java.desktop/sun.lwawt=ALL-UNNAMED"
)
if (Test-Path $iconFile) {
    Write-Host "Using icon: $iconFile" -ForegroundColor Gray
    $jpackageArgs += "--icon", $iconFile
} else {
    Write-Host "No app.ico found. Place icon at: src\main\resources\icons\app.ico" -ForegroundColor Yellow
}

& jpackage $jpackageArgs

if ($LASTEXITCODE -ne 0) {
    Write-Host "jpackage failed. Ensure JDK 14+ is in PATH." -ForegroundColor Red
    if (Test-Path $shortTempDir) { Remove-Item -Path $shortTempDir -Recurse -Force -ErrorAction SilentlyContinue }
    if (Test-Path $tempInputDir) { Remove-Item -Path $tempInputDir -Recurse -Force -ErrorAction SilentlyContinue }
    Read-Host "Press Enter to exit"
    exit 1
}

if (Test-Path $shortTempDir) { Remove-Item -Path $shortTempDir -Recurse -Force -ErrorAction SilentlyContinue }
if (Test-Path $tempInputDir) { Remove-Item -Path $tempInputDir -Recurse -Force -ErrorAction SilentlyContinue }

Write-Host ""
Write-Host "Build successful." -ForegroundColor Green
Write-Host "Output: target\dist\Vercel Desktop\" -ForegroundColor Green
Write-Host "Run: target\dist\Vercel Desktop\Vercel Desktop.exe" -ForegroundColor Gray
Write-Host "Note: First run may download JCEF natives." -ForegroundColor Gray
Write-Host ""
Read-Host "Press Enter to exit"
