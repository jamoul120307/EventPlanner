param([int]$Port = 5555)
. "$PSScriptRoot\common.ps1"
$java = Get-JavaExecutable
$jar = Get-ProjectJar
Push-Location $ProjectRoot
try { & $java '-Dfile.encoding=UTF-8' '-cp' $jar 'eventplanner.server.ServerMain' $Port }
finally { Pop-Location }
