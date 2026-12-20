param(
    [string]$OutApk = "FreeMeo-OnThe8s-Rust-v9.6.0-android6.apk"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$rustRoot = Join-Path $root "..\freemeo-rust"
$env:JAVA_HOME = "C:\Android\jdk17\jdk-17.0.21.1+2"
$env:ANDROID_HOME = "C:\Android\sdk"
$env:PATH = "$env:JAVA_HOME\bin;C:\Android\sdk\build-tools\34.0.0;$env:PATH"

Write-Host "==> Building Rust FFI libraries (armeabi-v7a + arm64-v8a)..."
Push-Location $rustRoot
try {
    cargo build --release --target armv7-linux-androideabi -p freemeo-ffi
    if ($LASTEXITCODE -ne 0) { throw "ARMv7 build failed" }
    cargo build --release --target aarch64-linux-android -p freemeo-ffi
    if ($LASTEXITCODE -ne 0) { throw "ARM64 build failed" }
} finally {
    Pop-Location
}

$v7Dst = Join-Path $root "app\src\main\jniLibs\armeabi-v7a"
$v8Dst = Join-Path $root "app\src\main\jniLibs\arm64-v8a"
New-Item -ItemType Directory -Force -Path $v7Dst, $v8Dst | Out-Null
Copy-Item -Force (Join-Path $rustRoot "target\armv7-linux-androideabi\release\libfreemeo_ffi.so") $v7Dst
Copy-Item -Force (Join-Path $rustRoot "target\aarch64-linux-android\release\libfreemeo_ffi.so") $v8Dst

Write-Host "==> Building Android APK..."
Push-Location $root
try {
    if (Test-Path "$root\gradlew.bat") {
        & "$root\gradlew.bat" assembleRelease
    } else {
        & "$env:JAVA_HOME\bin\java.exe" -cp "$root\gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain assembleRelease
    }
    if ($LASTEXITCODE -ne 0) { throw "Gradle assembleRelease failed" }
} finally {
    Pop-Location
}

$unsigned = Join-Path $root "app\build\outputs\apk\release\app-release-unsigned.apk"
$aligned = "$OutApk.aligned"
zipalign -f 4 $unsigned $aligned
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }
apksigner sign --ks "$env:USERPROFILE\.android\debug.keystore" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled false --out $OutApk $aligned
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }
Remove-Item -Force $aligned -ErrorAction SilentlyContinue
apksigner verify --verbose $OutApk
Write-Host "==> Built and verified: $OutApk"
