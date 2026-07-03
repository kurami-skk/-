# Build APK - Step by step
$ErrorActionPreference = "SilentlyContinue"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$SdkDir = "$env:USERPROFILE\Android\sdk"

Write-Host "=== Step 1: Install JDK ===" -ForegroundColor Yellow

# Check Java
$javaVer = (java -version 2>&1) -join "`n"
if ($javaVer -match "version ""(1[7-9]|2[0-9])") {
    Write-Host "JDK OK: $($Matches[0])" -ForegroundColor Green
} else {
    Write-Host "Installing JDK 17 via winget..." -ForegroundColor Yellow
    winget install "Microsoft.OpenJDK.17" --accept-source-agreements --silent 2>&1 | Out-Null
    # Try to find and set JAVA_HOME
    $jdkPaths = @(
        "C:\Program Files\Microsoft\jdk-*",
        "C:\Program Files\Java\jdk-*",
        "C:\Program Files\Eclipse Adoptium\jdk-*"
    )
    foreach ($p in $jdkPaths) {
        $dir = Resolve-Path $p -ErrorAction SilentlyContinue
        if ($dir) {
            $env:JAVA_HOME = $dir.Path
            $env:Path = "$($dir.Path)\bin;$env:Path"
            Write-Host "JDK found at: $($dir.Path)" -ForegroundColor Green
            break
        }
    }
}

# Verify Java
java -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "JDK installation failed! Please install manually." -ForegroundColor Red
    exit 1
}

Write-Host "`n=== Step 2: Setup Android SDK ===" -ForegroundColor Yellow

# Create SDK directory
New-Item -ItemType Directory -Path "$SdkDir\licenses" -Force | Out-Null

# Accept licenses
"24333f8a63b6825ea9c5514f83c2829b004d1fee" | Set-Content "$SdkDir\licenses\android-sdk-license"
"84831b9409646a918e30573bab4c9c91346d8abd" | Set-Content "$SdkDir\licenses\android-sdk-preview-license"

# Create local.properties
"sd" + "k.dir=$SdkDir" | Set-Content "$ScriptDir\local.properties"

Write-Host "`n=== Step 3: Build APK ===" -ForegroundColor Yellow
Write-Host "This will download Gradle and dependencies (~500MB)..." -ForegroundColor Yellow
Write-Host "Please wait, may take 5-10 minutes..." -ForegroundColor Yellow

Set-Location $ScriptDir

# Create gradlew if not exists
if (-not (Test-Path "$ScriptDir\gradlew.bat")) {
    # Simple gradle wrapper call
    $gradleDir = "$env:USERPROFILE\.gradle\wrapper\dists"
    New-Item -ItemType Directory -Path "$ScriptDir\gradle\wrapper" -Force | Out-Null
}

# Try to use gradle directly
try {
    $env:ANDROID_HOME = $SdkDir
    $env:ANDROID_SDK_ROOT = $SdkDir

    # Download gradle if needed
    $gradleZip = "$env:TEMP\gradle.zip"
    $gradleBin = "$env:USERPROFILE\.gradle\gradle-8.5\bin\gradle.bat"
    if (-not (Test-Path $gradleBin)) {
        Write-Host "Downloading Gradle..." -ForegroundColor Yellow
        Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-8.5-bin.zip" -OutFile $gradleZip -UseBasicParsing
        Expand-Archive -Path $gradleZip -DestinationPath "$env:USERPROFILE\.gradle" -Force
        Remove-Item $gradleZip -Force
    }

    # Build
    & $gradleBin assembleDebug --no-daemon

    if ($LASTEXITCODE -eq 0) {
        $apk = Get-ChildItem "$ScriptDir\app\build\outputs\apk\debug\*.apk" | Select-Object -First 1
        Write-Host "`n=== BUILD SUCCESS ===" -ForegroundColor Green
        Write-Host "APK: $($apk.FullName)" -ForegroundColor Cyan
        Write-Host "Size: $([math]::Round($apk.Length/1MB, 1)) MB" -ForegroundColor Cyan
    } else {
        Write-Host "`n=== BUILD FAILED ===" -ForegroundColor Red
    }
}
catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
