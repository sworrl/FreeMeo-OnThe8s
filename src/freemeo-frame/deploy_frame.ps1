param(
    [Parameter(Mandatory=$true)][string]$ApkPath,
    [string]$FrameIp = "10.3.70.255",
    [int]$Port = 8088,
    [int]$WaitSeconds = 20
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $ApkPath)) { throw "APK not found: $ApkPath" }
$size = (Get-Item $ApkPath).Length
Write-Host "==> Uploading $ApkPath ($size bytes) to http://${FrameIp}:${Port}/api/system/install ..."

Add-Type -AssemblyName System.Net.Http
$handler = New-Object System.Net.Http.HttpClientHandler
$client = New-Object System.Net.Http.HttpClient($handler)
$client.Timeout = [TimeSpan]::FromSeconds(180)
$stream = [System.IO.File]::OpenRead($ApkPath)
try {
    $content = New-Object System.Net.Http.StreamContent($stream, 65536)
    $content.Headers.ContentType = New-Object System.Net.Http.Headers.MediaTypeHeaderValue("application/vnd.android.package-archive")
    $content.Headers.ContentLength = $size
    $resp = $client.PostAsync("http://${FrameIp}:${Port}/api/system/install", $content).GetAwaiter().GetResult()
    $body = $resp.Content.ReadAsStringAsync().GetAwaiter().GetResult()
    Write-Host "HTTP $([int]$resp.StatusCode): $body"
    if (-not $resp.IsSuccessStatusCode) {
        throw "OTA install failed: HTTP $([int]$resp.StatusCode) $body"
    }
} finally {
    $stream.Dispose()
    $client.Dispose()
    $handler.Dispose()
}

Write-Host "==> Waiting ${WaitSeconds}s for detached install + relaunch..."
Start-Sleep -Seconds $WaitSeconds

for ($i = 1; $i -le 4; $i++) {
    try {
        $status = Invoke-RestMethod -Uri "http://${FrameIp}:${Port}/api/status" -TimeoutSec 8
        Write-Host "==> Live frame status (attempt $i):"
        $status | ConvertTo-Json -Depth 4
        exit 0
    } catch {
        Write-Host "    Attempt $i failed: $($_.Exception.Message)"
        Start-Sleep -Seconds 5
    }
}
throw "Frame did not respond on http://${FrameIp}:${Port}/api/status after OTA"
