param([string]$ServerHost = '127.0.0.1', [int]$Port = 5555)
. "$PSScriptRoot\common.ps1"
$java = Get-JavaExecutable 'javaw.exe'
$jar = Get-ProjectJar
Start-Process -FilePath $java -ArgumentList @('-Dfile.encoding=UTF-8', '-cp', "`"$jar`"", 'eventplanner.client.ClientMain', $ServerHost, $Port) -WorkingDirectory $ProjectRoot | Out-Null
