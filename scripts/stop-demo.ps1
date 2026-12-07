. "$PSScriptRoot\common.ps1"
$runtime = Join-Path $ProjectRoot '.runtime'
$serverPidFile = Join-Path $runtime 'server-process.pid'
if (Test-Path -LiteralPath $serverPidFile) {
    $serverProcessId = [int](Get-Content -LiteralPath $serverPidFile)
    $process = Get-CimInstance Win32_Process -Filter "ProcessId = $serverProcessId" -ErrorAction SilentlyContinue
    if ($process -and $process.CommandLine -like '*eventplanner.server.ServerMain*' -and $process.CommandLine -like "*$ProjectRoot*") { Stop-Process -Id $serverProcessId }
}
$asciiRoot = Get-AsciiProjectRoot
$mysqlAdmin = Join-Path $asciiRoot 'tools\mysql-8.4.13.1-winx64\bin\mysqladmin.exe'
$adminConfig = Join-Path $asciiRoot '.runtime\mysql-admin.cnf'
if ((Test-Path -LiteralPath $mysqlAdmin) -and (Test-Path -LiteralPath $adminConfig)) {
    & $mysqlAdmin "--defaults-extra-file=$adminConfig" 'shutdown'
    if ($LASTEXITCODE -ne 0) { throw 'Could not stop the project MySQL server.' }
}
Write-Host 'Project services stopped. Saved supplier data remains in .runtime/mysql-data.'
