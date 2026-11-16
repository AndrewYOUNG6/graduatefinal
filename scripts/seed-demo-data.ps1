[CmdletBinding()]
param()
$ErrorActionPreference='Stop'
$repoRoot=Split-Path -Parent $PSScriptRoot
$config=Join-Path $repoRoot 'server\src\main\resources\application-tidb-local.yml'
if(-not (Test-Path -LiteralPath $config)){throw 'application-tidb-local.yml is missing.'}
Push-Location (Join-Path $repoRoot 'server')
try{& mvn.cmd spring-boot:run '-Dspring-boot.run.profiles=tidb-local' '-Dspring-boot.run.arguments=--spring.main.web-application-type=none --stylelab.database.require-tidb=true --stylelab.demo.enabled=true --stylelab.demo.exit-after-run=true';if($LASTEXITCODE-ne 0){throw 'Demo data seeding failed.'}}
finally{Pop-Location}
