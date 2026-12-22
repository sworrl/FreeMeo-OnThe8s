param(
    [string]$FrameApk = "",
    [string]$OutApk = ""
)

$ErrorActionPreference = "Stop"
$linkRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$repoRoot = Resolve-Path (Join-Path $linkRoot "..\..")

if ([string]::IsNullOrWhiteSpace($FrameApk)) {
    $FrameApk = Join-Path $repoRoot "FreeMeo-OnThe8s-Rust-v9.6.0-android6.apk"
}
if ([string]::IsNullOrWhiteSpace($OutApk)) {
    $OutApk = Join-Path $repoRoot "FreeMeo-v2.2.0-release.apk"
}

$env:JAVA_HOME = "C:\Android\jdk17\jdk-17.0.21.1+2"
$env:ANDROID_HOME = "C:\Android\sdk"
$env:PATH = "$env:JAVA_HOME\bin;C:\Android\sdk\build-tools\34.0.0;$env:PATH"

$payloadDir = Join-Path $linkRoot "app\src\main\assets\payload"
New-Item -ItemType Directory -Force -Path $payloadDir | Out-Null
$payloadDst = Join-Path $payloadDir "freemeo-onthe8s.apk"
if (Test-Path $FrameApk) {
    Write-Host "==> Embedding clean frame APK: $FrameApk"
    Copy-Item -Force $FrameApk $payloadDst
} else {
    Write-Host "==> Warning: Frame APK not found at $FrameApk (building without bundled payload)"
}

Write-Host "==> Running JVM unit tests and building freemeo-link..."
Push-Location $linkRoot
try {
    $wrapper = Join-Path $linkRoot "gradlew.bat"
    if (Test-Path $wrapper) {
        & $wrapper testDebugUnitTest assembleRelease
    } else {
        & "$env:JAVA_HOME\bin\java.exe" -cp "$linkRoot\gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain testDebugUnitTest assembleRelease
    }
    if ($LASTEXITCODE -ne 0) { throw "Gradle build/test failed" }
} finally {
    Pop-Location
}

$unsigned = Join-Path $linkRoot "app\build\outputs\apk\release\FreeMeo-v2.2.0-release-unsigned.apk"
if (-not (Test-Path $unsigned)) {
    $unsigned = Join-Path $linkRoot "app\build\outputs\apk\release\FreeMeo-v2.2.0-release.apk"
}
if (-not (Test-Path $unsigned)) {
    $unsigned = Get-ChildItem -Path (Join-Path $linkRoot "app\build\outputs\apk\release") -Filter "*.apk" | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $unsigned -or -not (Test-Path $unsigned)) {
    throw "Could not locate unsigned release APK"
}

$aligned = "$OutApk.aligned"
zipalign -f 4 $unsigned $aligned
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }
apksigner sign --ks "$env:USERPROFILE\.android\debug.keystore" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled false --out $OutApk $aligned
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }
Remove-Item -Force $aligned -ErrorAction SilentlyContinue
apksigner verify --verbose $OutApk
Write-Host "==> Built and verified: $OutApk"
