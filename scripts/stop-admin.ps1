[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$runtimeDir = Join-Path $repoRoot '.runtime\admin'

function Stop-TrackedProcess([string]$name, [string]$pidFile) {
    if (-not (Test-Path -LiteralPath $pidFile)) {
        Write-Host "$name has no recorded PID."
        return
    }

    $processId = [int](Get-Content -Raw -LiteralPath $pidFile).Trim()
    $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "Stopping $name (PID $processId)..." -ForegroundColor Cyan
        & taskkill.exe /PID $processId /T /F 2>$null | Out-Null
    } else {
        Write-Host "$name is already stopped."
    }
    Remove-Item -LiteralPath $pidFile -Force -ErrorAction SilentlyContinue
}

Stop-TrackedProcess 'Vue admin' (Join-Path $runtimeDir 'admin.pid')
Stop-TrackedProcess 'Spring Boot' (Join-Path $runtimeDir 'server.pid')
Write-Host 'Admin system stopped.' -ForegroundColor Green
