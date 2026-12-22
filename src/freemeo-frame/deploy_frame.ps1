param(
    [Parameter(Mandatory=$true)][string]$ApkPath,
    [string]$FrameIp = "192.168.1.100",
    [int]$Port = 8088,
    [int]$InitialWaitSeconds = 15,
    [int]$TimeoutSeconds = 180
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $ApkPath)) { throw "APK not found: $ApkPath" }
$size = (Get-Item $ApkPath).Length

$preUptime = $null
$preVersion = $null
try {
    $pre = Invoke-RestMethod -Uri "http://${FrameIp}:${Port}/api/status" -TimeoutSec 5
    $preUptime = $pre.appUptimeSec
    $preVersion = $pre.version
    Write-Host "==> Pre-OTA status: version=$preVersion appUptimeSec=$preUptime"
} catch {
    Write-Host "==> Pre-OTA status unavailable: $($_.Exception.Message)"
}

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

Write-Host "==> Waiting ${InitialWaitSeconds}s before polling for restart (timeout ${TimeoutSeconds}s)..."
Start-Sleep -Seconds $InitialWaitSeconds

$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
$sawDrop = $false
$lastUptime = $preUptime
$attempt = 0

while ((Get-Date) -lt $deadline) {
    $attempt++
    try {
        $status = Invoke-RestMethod -Uri "http://${FrameIp}:${Port}/api/status" -TimeoutSec 5
        $curUptime = $status.appUptimeSec
        $restarted = $sawDrop -or (($null -ne $lastUptime) -and ($curUptime -lt $lastUptime)) -or (($null -ne $preUptime) -and ($curUptime -lt $preUptime))
        if ($restarted) {
            Write-Host "==> Restart confirmed (attempt $attempt, version=$($status.version), appUptimeSec=$curUptime):"
            $status | ConvertTo-Json -Depth 4
            exit 0
        }
        Write-Host "    Attempt $attempt : old process still up (version=$($status.version), appUptimeSec=$curUptime)"
        $lastUptime = $curUptime
    } catch {
        $sawDrop = $true
        Write-Host "    Attempt $attempt : frame restarting ($($_.Exception.Message))"
    }
    Start-Sleep -Seconds 5
}

throw "Timed out after ${TimeoutSeconds}s waiting for frame restart on http://${FrameIp}:${Port}/api/status"
