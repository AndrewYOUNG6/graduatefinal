[CmdletBinding()]
param(
    [ValidateSet('tidb-local')]
    [string]$Profile = 'tidb-local',
    [int]$ServerPort = 8080,
    [int]$AdminPort = 5173
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$serverDir = Join-Path $repoRoot 'server'
$adminDir = Join-Path $repoRoot 'admin'
$runtimeDir = Join-Path $repoRoot '.runtime\admin'
$serverPidFile = Join-Path $runtimeDir 'server.pid'
$adminPidFile = Join-Path $runtimeDir 'admin.pid'
$tidbConfig = Join-Path $serverDir 'src\main\resources\application-tidb-local.yml'

function Get-Executable([string]$name) {
    $command = Get-Command $name -ErrorAction SilentlyContinue
    if (-not $command) { throw "$name was not found. Install it and add it to PATH." }
    return $command.Source
}

function Test-Port([int]$port) {
    $client = [System.Net.Sockets.TcpClient]::new()
    try {
        $task = $client.ConnectAsync('127.0.0.1', $port)
        return $task.Wait(300) -and $client.Connected
    } catch { return $false } finally { $client.Dispose() }
}

function Test-Url([string]$url) {
    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 2
        return $response.StatusCode -ge 200 -and $response.StatusCode -lt 500
    } catch { return $false }
}

function Wait-Url([string]$url, [int]$seconds, [System.Diagnostics.Process]$process) {
    $deadline = (Get-Date).AddSeconds($seconds)
    while ((Get-Date) -lt $deadline) {
        if ($process.HasExited) { return $false }
        try {
            $response = Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 2
            if ($response.StatusCode -ge 200 -and $response.StatusCode -lt 500) { return $true }
        } catch {}
        Start-Sleep -Milliseconds 500
    }
    return $false
}

function Stop-StartedProcess([System.Diagnostics.Process]$process) {
    if ($process -and -not $process.HasExited) {
        & taskkill.exe /PID $process.Id /T /F 2>$null | Out-Null
    }
}

New-Item -ItemType Directory -Force -Path $runtimeDir | Out-Null

$serverIsStyleLab = Test-Url "http://127.0.0.1:$ServerPort/api/v1/templates"
$adminIsStyleLab = Test-Url "http://127.0.0.1:$AdminPort"
if ($serverIsStyleLab -and $adminIsStyleLab) {
    Write-Host 'StyleLab admin system is already running.' -ForegroundColor Green
    Write-Host "Admin UI: http://127.0.0.1:$AdminPort"
    Write-Host "Backend:  http://127.0.0.1:$ServerPort"
    exit 0
}

if (Test-Port $ServerPort) { throw "Port $ServerPort is already in use. Run scripts\stop-admin.cmd or choose another port." }
if (Test-Port $AdminPort) { throw "Port $AdminPort is already in use. Run scripts\stop-admin.cmd or choose another port." }
if (-not (Test-Path (Join-Path $adminDir 'node_modules'))) { throw 'admin/node_modules is missing. Run npm install in the admin directory first.' }
if (-not (Test-Path -LiteralPath $tidbConfig)) { throw 'application-tidb-local.yml is missing. Configure TiDB Cloud before starting the admin system.' }

$maven = Get-Executable 'mvn.cmd'
$npm = Get-Executable 'npm.cmd'
$serverOut = Join-Path $runtimeDir 'server.out.log'
$serverErr = Join-Path $runtimeDir 'server.err.log'
$adminOut = Join-Path $runtimeDir 'admin.out.log'
$adminErr = Join-Path $runtimeDir 'admin.err.log'

# Start-Process 会再次解析 ArgumentList。不要把多个 Spring Boot 参数放在同一个
# 含空格的 Maven 属性中，否则后半段会被 Maven 当成自身的命令行选项。
# tidb-local Profile 已在 application-tidb.yml 中强制 require-tidb=true。
$serverProcess = $null
$adminProcess = $null
try {
    Write-Host "[1/2] Starting Spring Boot ($Profile, port $ServerPort)..." -ForegroundColor Cyan
    $serverProcess = Start-Process -FilePath $maven -ArgumentList "-o -s maven-settings.xml spring-boot:run -Dspring-boot.run.arguments=--server.port=$ServerPort -Dspring-boot.run.profiles=$Profile" -WorkingDirectory $serverDir -WindowStyle Hidden -RedirectStandardOutput $serverOut -RedirectStandardError $serverErr -PassThru
    Set-Content -Encoding ASCII -Path $serverPidFile -Value $serverProcess.Id

    if (-not (Wait-Url "http://127.0.0.1:$ServerPort/api/v1/templates" 90 $serverProcess)) {
        Write-Host 'Spring Boot failed to start. Recent logs:' -ForegroundColor Red
        if (Test-Path $serverErr) { Get-Content $serverErr -Tail 30 }
        if (Test-Path $serverOut) { Get-Content $serverOut -Tail 30 }
        throw 'Spring Boot was not ready within 90 seconds.'
    }

    Write-Host "[2/2] Starting Vue admin (port $AdminPort)..." -ForegroundColor Cyan
    $env:STYLELAB_API_TARGET = "http://127.0.0.1:$ServerPort"
    $adminProcess = Start-Process -FilePath $npm -ArgumentList "run dev -- --host 127.0.0.1 --port $AdminPort" -WorkingDirectory $adminDir -WindowStyle Hidden -RedirectStandardOutput $adminOut -RedirectStandardError $adminErr -PassThru
    Set-Content -Encoding ASCII -Path $adminPidFile -Value $adminProcess.Id

    if (-not (Wait-Url "http://127.0.0.1:$AdminPort" 30 $adminProcess)) {
        Write-Host 'Vue admin failed to start. Recent logs:' -ForegroundColor Red
        if (Test-Path $adminErr) { Get-Content $adminErr -Tail 30 }
        if (Test-Path $adminOut) { Get-Content $adminOut -Tail 30 }
        throw 'Vue admin was not ready within 30 seconds.'
    }

    Write-Host ''
    Write-Host 'Admin system started successfully.' -ForegroundColor Green
    Write-Host "Admin UI: http://127.0.0.1:$AdminPort"
    Write-Host "Backend:  http://127.0.0.1:$ServerPort"
    Write-Host "Logs:     $runtimeDir"
    Write-Host 'Stop with: scripts\stop-admin.cmd'
} catch {
    Stop-StartedProcess $adminProcess
    Stop-StartedProcess $serverProcess
    Remove-Item -LiteralPath $adminPidFile -Force -ErrorAction SilentlyContinue
    Remove-Item -LiteralPath $serverPidFile -Force -ErrorAction SilentlyContinue
    throw
} finally {
    Remove-Item Env:STYLELAB_API_TARGET -ErrorAction SilentlyContinue
}
