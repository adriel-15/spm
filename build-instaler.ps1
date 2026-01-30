# ===============================================
# Build and package SPM for Windows
# ===============================================
# PowerShell script
# Run in PowerShell with admin rights if needed

# Stop on errors
$ErrorActionPreference = "Stop"

# -------------------------------
# Step 1: Build with Maven
# -------------------------------
Write-Host "Cleaning and building the project with Maven..."
mvn clean package javafx:jlink

# -------------------------------
# Step 2: Prepare input directory
# -------------------------------
$inputDir = "target\jpackage\input"
if (-Not (Test-Path $inputDir)) {
    Write-Host "Creating input directory: $inputDir"
    New-Item -ItemType Directory -Path $inputDir | Out-Null
}

Write-Host "Copying application JAR and MySQL connector..."
Copy-Item "target\spm-1.0.0.jar" $inputDir
Copy-Item "$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\9.3.0\mysql-connector-j-9.3.0.jar" $inputDir

# -------------------------------
# Step 3: Prepare database config path
# -------------------------------
$dbConfig = "C:\ProgramData\SPM\spmdb.properties"
if (-Not (Test-Path (Split-Path $dbConfig))) {
    Write-Host "Creating config directory: $(Split-Path $dbConfig)"
    New-Item -ItemType Directory -Path (Split-Path $dbConfig) | Out-Null
}

# -------------------------------
# Step 4: Prepare icon path
# -------------------------------
$iconFile = "src\main\resources\icons\spm_icon.ico"
if (-Not (Test-Path $iconFile)) {
    Write-Warning "Icon file not found at $iconFile. The .exe will not have a custom icon."
    $iconFile = $null
}

# -------------------------------
# Step 5: Package with jpackage
# -------------------------------
$installerDest = "target\installer"
if (-Not (Test-Path $installerDest)) {
    New-Item -ItemType Directory -Path $installerDest | Out-Null
}

Write-Host "Running jpackage..."
$jpackageArgs = @(
    "--type", "exe"
    "--name", "SPM"
    "--app-version", "1.0.0"
    "--vendor", "Sakurai Software"
    "--input", $inputDir
    "--module", "com.rosan/com.rosan.spm.App"
    "--runtime-image", "target\image"
    "--dest", $installerDest
    "--win-shortcut"
    "--win-menu"
    "--win-menu-group", "Sakurai Software"
    "--win-shortcut-name", "Sakurai Properties Manager"
    "--java-options", "-Dspm.config=$dbConfig"
)

if ($iconFile) {
    $jpackageArgs += "--icon"
    $jpackageArgs += $iconFile
}

# Run jpackage
& jpackage @jpackageArgs

Write-Host "==========================================="
Write-Host "Build and packaging complete!"
Write-Host "Installer located at: $installerDest"
Write-Host "==========================================="
