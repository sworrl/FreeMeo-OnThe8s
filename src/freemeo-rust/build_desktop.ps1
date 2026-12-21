param(
    [string]$Thumbprint = "1DD591FE302792619448B852E6D30BB4CAB30833"
)

$ErrorActionPreference = "Stop"
$rustRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$exePath = Join-Path $rustRoot "target\release\freemeo-desktop.exe"

Write-Host "==> Building freemeo-desktop (release)..."
Push-Location $rustRoot
try {
    cargo build --release -p freemeo-desktop
    if ($LASTEXITCODE -ne 0) { throw "cargo build failed with exit code $LASTEXITCODE" }
} finally {
    Pop-Location
}

if (-not (Test-Path $exePath)) {
    throw "Expected binary not found at $exePath"
}

$loaderDst = Join-Path (Split-Path -Parent $exePath) "WebView2Loader.dll"
$loaderSrc = Get-ChildItem (Join-Path $rustRoot "target\release\build\webview2-com-sys") -Filter "WebView2Loader.dll" -Recurse |
    Where-Object { $_.Directory.Name -eq "x64" } |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1
if (-not $loaderSrc) {
    throw "WebView2Loader.dll (x64) not found under target\release\build\webview2-com-sys"
}
Copy-Item -Force $loaderSrc.FullName $loaderDst
Write-Host "==> Copied WebView2Loader.dll ($($loaderSrc.Length) bytes) -> $loaderDst"

$cert = Get-Item "Cert:\CurrentUser\My\$Thumbprint" -ErrorAction Stop
Write-Host "==> Signing $exePath with $($cert.Subject)..."
$sigResult = Set-AuthenticodeSignature -FilePath $exePath -Certificate $cert -HashAlgorithm SHA256
if ($sigResult.Status -ne "Valid") {
    throw "Authenticode signing failed: Status=$($sigResult.Status) Message=$($sigResult.StatusMessage)"
}

$verify = Get-AuthenticodeSignature -FilePath $exePath
$item = Get-Item $exePath
Write-Host "==> Verified: $($item.FullName)"
Write-Host "    SizeBytes: $($item.Length)"
Write-Host "    Status:    $($verify.Status)"
Write-Host "    Subject:   $($verify.SignerCertificate.Subject)"
Write-Host "    Thumbprint:$($verify.SignerCertificate.Thumbprint)"
if ($verify.Status -ne "Valid") {
    throw "Signature verification failed: $($verify.Status)"
}
