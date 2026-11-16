[CmdletBinding()]
param()
$ErrorActionPreference='Stop'
$repoRoot=Split-Path -Parent $PSScriptRoot
$config=Join-Path $repoRoot 'server\src\main\resources\application-tidb-local.yml'
if(-not (Test-Path -LiteralPath $config)){throw 'application-tidb-local.yml is missing.'}
$answer=Read-Host 'Only demo-* data will be removed from TiDB Cloud. Type CLEAN to continue'
if($answer-ne 'CLEAN'){Write-Host 'Cancelled.';exit 0}
Push-Location (Join-Path $repoRoot 'server')
try{& mvn.cmd spring-boot:run '-Dspring-boot.run.profiles=tidb-local' '-Dspring-boot.run.arguments=--spring.main.web-application-type=none --stylelab.database.require-tidb=true --stylelab.demo.enabled=true --stylelab.demo.clean=true --stylelab.demo.exit-after-run=true';if($LASTEXITCODE-ne 0){throw 'Demo data cleanup failed.'}}
finally{Pop-Location}
