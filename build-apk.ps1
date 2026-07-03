<#
 .SYNOPSIS
  求职防骗助手 - 一键 APK 构建脚本
  自动安装 JDK + Android SDK，编译 APK
#>

$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$AndroidSdkDir = "$env:USERPROFILE\Android\sdk"
$CmdlineToolsZip = "$env:TEMP\cmdline-tools.zip"
$CmdlineToolsDir = "$AndroidSdkDir\cmdline-tools\latest"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  🛡️ 求职防骗助手 - APK 构建工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# ===== 1. 安装 JDK 17 =====
Write-Host "📦 [1/4] 安装 JDK 17..." -ForegroundColor Yellow
$javaCheck = java -version 2>&1
if ($LASTEXITCODE -eq 0 -and $javaCheck -match "17|18|19|20|21") {
    Write-Host "   ✅ JDK 已安装" -ForegroundColor Green
} else {
    Write-Host "   ⏳ 正在通过 winget 安装 Eclipse Temurin JDK 17..." -ForegroundColor Yellow
    winget install "Eclipse Temurin JDK with Hotspot 17" --accept-source-agreements --silent 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        # 重试：使用 Microsoft 版本的 JDK
        Write-Host "   ⏳ 尝试安装 Microsoft JDK 17..." -ForegroundColor Yellow
        winget install "Microsoft.OpenJDK.17" --accept-source-agreements --silent 2>&1 | Out-Null
    }
    # 设置 JAVA_HOME
    $javaPaths = @(
        "$env:ProgramFiles\Microsoft\jdk-17*\bin",
        "$env:ProgramFiles\Eclipse Adoptium\jdk-17*\bin",
        "$env:ProgramFiles\Java\jdk-17*\bin"
    )
    $foundJava = $false
    foreach ($p in $javaPaths) {
        $fullPath = Resolve-Path $p -ErrorAction SilentlyContinue
        if ($fullPath) {
            $env:Path = "$fullPath;$env:Path"
            $foundJava = $true
            Write-Host "   ✅ JDK 安装完成" -ForegroundColor Green
            break
        }
    }
    if (-not $foundJava) {
        Write-Host "   ⚠️ JDK 安装后需要重启终端，请重新运行此脚本" -ForegroundColor Red
        exit 1
    }
}

# ===== 2. 下载 Android SDK =====
Write-Host "📦 [2/4] 配置 Android SDK..." -ForegroundColor Yellow

if (-not (Test-Path "$CmdlineToolsDir\bin\sdkmanager.bat")) {
    Write-Host "   ⏳ 下载 Android 命令行工具..." -ForegroundColor Yellow
    
    # 下载 cmdline-tools
    $url = "https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip"
    Invoke-WebRequest -Uri $url -OutFile $CmdlineToolsZip -UseBasicParsing
    
    # 解压到临时位置
    $extractDir = "$env:TEMP\android-cmd"
    if (Test-Path $extractDir) { Remove-Item $extractDir -Recurse -Force }
    Expand-Archive -Path $CmdlineToolsZip -DestinationPath $extractDir -Force
    
    # 创建正确的目录结构
    if (-not (Test-Path $CmdlineToolsDir)) {
        New-Item -ItemType Directory -Path $CmdlineToolsDir -Force | Out-Null
    }
    Move-Item "$extractDir\cmdline-tools\*" "$CmdlineToolsDir\" -Force -ErrorAction SilentlyContinue
    Remove-Item $extractDir -Recurse -Force
    Remove-Item $CmdlineToolsZip -Force -ErrorAction SilentlyContinue
    Write-Host "   ✅ 命令行工具下载完成" -ForegroundColor Green
} else {
    Write-Host "   ✅ 命令行工具已存在" -ForegroundColor Green
}

# 设置 ANDROID_HOME
$env:ANDROID_HOME = $AndroidSdkDir
$env:ANDROID_SDK_ROOT = $AndroidSdkDir
$sdkManager = "$CmdlineToolsDir\bin\sdkmanager.bat"

# ===== 3. 安装必要的 SDK 组件 =====
Write-Host "📦 [3/4] 安装 Android SDK 组件（首次需要下载约 500MB）..." -ForegroundColor Yellow

# 接受所有许可证
New-Item -ItemType Directory -Path "$AndroidSdkDir\licenses" -Force | Out-Null
"24333f8a63b6825ea9c5514f83c2829b004d1fee" | Set-Content "$AndroidSdkDir\licenses\android-sdk-license"
"84831b9409646a918e30573bab4c9c91346d8abd" | Set-Content "$AndroidSdkDir\licenses\android-sdk-preview-license"

# 安装 build-tools, platform, platform-tools
& $sdkManager "build-tools;34.0.0" "platforms;android-34" "platform-tools" 2>&1 | Out-Null
Write-Host "   ✅ SDK 组件安装完成" -ForegroundColor Green

# ===== 4. 创建 local.properties =====
Write-Host "📦 [4/4] 配置项目并编译 APK..." -ForegroundColor Yellow
$localProp = @"
sdk.dir=$AndroidSdkDir
"@
Set-Content "$ScriptDir\local.properties" $localProp

# ===== 5. 编译 APK =====
Write-Host ""
Write-Host "🔨 开始编译 APK..." -ForegroundColor Magenta
Write-Host "    首次编译需要下载 Gradle 和依赖，请耐心等待..." -ForegroundColor DarkYellow
Write-Host ""

Set-Location $ScriptDir

# 下载 Gradle（如果没有）
$gradleZip = "$env:TEMP\gradle-8.5-bin.zip"
$gradleDir = "$env:USERPROFILE\.gradle\gradle-8.5"
if (-not (Test-Path "$gradleDir\bin\gradle.bat")) {
    Write-Host "   ⏳ 下载 Gradle 8.5..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-8.5-bin.zip" -OutFile $gradleZip -UseBasicParsing
    Expand-Archive -Path $gradleZip -DestinationPath "$env:USERPROFILE\.gradle" -Force
    Remove-Item $gradleZip -Force
    Write-Host "   ✅ Gradle 下载完成" -ForegroundColor Green
}

$env:Path = "$gradleDir\bin;$env:Path"

# 编译 APK
gradle assembleDebug --no-daemon --build-cache

if ($LASTEXITCODE -eq 0) {
    $apkPath = Get-ChildItem "$ScriptDir\app\build\outputs\apk\debug\*.apk" | Select-Object -First 1
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  ✅ APK 编译成功！" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "📱 APK 位置：" -ForegroundColor White
    Write-Host "   $($apkPath.FullName)" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "📏 文件大小：$([math]::Round($apkPath.Length / 1MB, 2)) MB" -ForegroundColor White
    Write-Host ""
    Write-Host "📲 安装方法：" -ForegroundColor White
    Write-Host "   1. 用数据线连接手机到电脑" -ForegroundColor White
    Write-Host "   2. 把 APK 文件复制到手机" -ForegroundColor White
    Write-Host "   3. 在手机上点击安装" -ForegroundColor White
    Write-Host "   4. 如提示未知来源，点击「设置→允许安装」" -ForegroundColor White
    Write-Host ""
    Write-Host "💡 也可以用微信/QQ发送到手机安装" -ForegroundColor White
} else {
    Write-Host ""
    Write-Host "❌ 编译失败，请检查错误信息" -ForegroundColor Red
    Write-Host "   常见问题：网络连接、硬盘空间不足" -ForegroundColor Yellow
}
