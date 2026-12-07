param([int]$ServerPort = 5555, [int]$DatabasePort = 3307)
. "$PSScriptRoot\common.ps1"
& "$PSScriptRoot\setup-local.ps1" -DatabasePort $DatabasePort
$jar = Get-ProjectJar
if (Test-ListeningPort $ServerPort) {
    $serverPidFile = Join-Path $ProjectRoot '.runtime\server-process.pid'
    if (-not (Test-Path -LiteralPath $serverPidFile)) { throw "Server port $ServerPort is in use. Stop the other application or select another port." }
    $savedServer = Get-CimInstance Win32_Process -Filter "ProcessId = $(Get-Content -LiteralPath $serverPidFile)" -ErrorAction SilentlyContinue
    if (-not $savedServer -or $savedServer.CommandLine -notlike '*eventplanner.server.ServerMain*' -or $savedServer.CommandLine -notlike "*$jar*") { throw "Server port $ServerPort is in use by another process." }
} else {
    $java = Get-JavaExecutable
    $runtime = Join-Path $ProjectRoot '.runtime'
    $process = Start-Process -FilePath $java -ArgumentList @('-Dfile.encoding=UTF-8', '-cp', "`"$jar`"", 'eventplanner.server.ServerMain', $ServerPort) -WorkingDirectory $ProjectRoot -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $runtime 'server.out.log') -RedirectStandardError (Join-Path $runtime 'server.err.log')
    Set-Content -LiteralPath (Join-Path $runtime 'server-process.pid') -Value $process.Id
    for ($attempt = 0; $attempt -lt 40; $attempt++) {
        if (Test-ListeningPort $ServerPort) { break }
        if ($process.HasExited) { throw 'Server could not start. Read .runtime/server.err.log.' }
        Start-Sleep -Milliseconds 250
    }
    if (-not (Test-ListeningPort $ServerPort)) { throw 'Server startup timed out. Read .runtime/server.err.log.' }
}
& "$PSScriptRoot\start-client.ps1" -Port $ServerPort
Write-Host 'EventPlanner is ready. In the desktop window, click Connect, select a supplier, edit, and save.'
