. "$PSScriptRoot\common.ps1"
$java = Get-JavaExecutable
$env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $java)
& "$PSScriptRoot\setup-local.ps1"
Push-Location $ProjectRoot
try { & mvn.cmd '-B' 'test' '-Deventplanner.integration=true'; if ($LASTEXITCODE -ne 0) { throw 'Tests failed.' } }
finally { Pop-Location }
