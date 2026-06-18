# ============================================
# Maven Auto Version Increment + Build Script
# ============================================

Write-Host "Reading current version from pom.xml..."

# Path to pom.xml
$pomPath = "pom.xml"

# Read first non-parent <version> tag
$versionLine = Select-String -Path $pomPath -Pattern "<version>.*</version>" | Where-Object { $_.Line -notmatch "<parent>" } | Select-Object -First 1

if (-not $versionLine) {
    Write-Host "Error: Could not find version tag in pom.xml"
    exit 1
}

# Extract the version text
$version = ($versionLine.Line -replace '.*<version>(.*)</version>.*', '$1').Trim()

Write-Host "Current version: $version"

# Validate and split version
if ($version -match '^(\d+)\.(\d+)\.(\d+)(-SNAPSHOT)?$') {
    $major = [int]$matches[1]
    $minor = [int]$matches[2]
    $patch = [int]$matches[3]
} else {
    Write-Host "Invalid version format in pom.xml. Expected something like 0.0.5-SNAPSHOT"
    exit 1
}

# Increment patch
$patch++
$newVersion = "$major.$minor.$patch-SNAPSHOT"

Write-Host "New version: $newVersion"

# Update version using Maven
Write-Host "Updating pom.xml version..."
mvn versions:set "-DnewVersion=$newVersion"

# Build project
Write-Host "Building project..."
mvn clean install

# Display output jar
$jarName = "target\EffiaSoftAFWK-$newVersion.jar"
if (Test-Path $jarName) {
    Write-Host "Build complete! JAR created:"
    Write-Host "   $jarName"
} else {
    Write-Host "Build finished, but JAR not found in target folder."
}