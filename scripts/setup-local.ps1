param([int]$DatabasePort = 3307)
. "$PSScriptRoot\common.ps1"
$tools = Join-Path $ProjectRoot 'tools'
$runtime = Join-Path $ProjectRoot '.runtime'
# MySQL's Windows launcher cannot reliably parse a non-ASCII executable path.
# A project-specific junction gives it an ASCII path without moving any files.
$alias = Get-AsciiProjectRoot
$mysqlHome = Join-Path $alias 'tools\mysql-8.4.13.1-winx64'
$mysql = Join-Path $mysqlHome 'bin\mysql.exe'
$mysqld = Join-Path $mysqlHome 'bin\mysqld.exe'
$data = Join-Path $alias '.runtime\mysql-data'
$admin = Join-Path $alias '.runtime\mysql-admin.cnf'
$pidFile = Join-Path $runtime 'mysql-process.pid'
New-Item -ItemType Directory -Path $tools,$runtime,(Join-Path $ProjectRoot 'config') -Force | Out-Null
if (-not (Test-Path -LiteralPath $mysqld)) {
    $archive = Join-Path $tools 'mysql.zip'
    Write-Host 'Downloading portable MySQL (268 MB, first run only)...'
    & curl.exe -f -L --retry 2 'https://cdn.mysql.com/Downloads/MySQL-8.4/mysql-8.4.13.1-winx64.zip' -o $archive
    if ($LASTEXITCODE -ne 0) { throw 'MySQL download failed.' }
    if ((Get-FileHash -LiteralPath $archive -Algorithm MD5).Hash -ne 'D05E97A33B1BB0F49D88F09447BC3F9C') { throw 'MySQL archive checksum mismatch.' }
    & tar.exe -xf $archive -C $tools
    if ($LASTEXITCODE -ne 0) { throw 'MySQL extraction failed.' }
}
$alreadyRunning = $false
if (Test-Path -LiteralPath $pidFile) {
    $savedPid = [int](Get-Content -LiteralPath $pidFile)
    $process = Get-Process -Id $savedPid -ErrorAction SilentlyContinue
    if ($process -and $process.Path -eq $mysqld -and (Test-TcpPort $DatabasePort)) { $alreadyRunning = $true }
}
if (-not $alreadyRunning -and (Test-TcpPort $DatabasePort)) { throw "Port $DatabasePort is in use by another process. Choose another -DatabasePort." }
$newDatabase = -not (Test-Path -LiteralPath (Join-Path $data 'mysql'))
if ($newDatabase) {
    Write-Host 'Initializing the project database (existing databases are untouched)...'
    $initializeArgs = @('--no-defaults', '--initialize-insecure', "--basedir=`"$mysqlHome`"", "--datadir=`"$data`"", '--console')
    $initialize = Start-Process -FilePath $mysqld -ArgumentList $initializeArgs -WindowStyle Hidden -Wait -PassThru -RedirectStandardOutput (Join-Path $runtime 'mysql-init.out.log') -RedirectStandardError (Join-Path $runtime 'mysql-init.err.log')
    if ($initialize.ExitCode -ne 0) { throw 'MySQL initialization failed. See .runtime/mysql-init.err.log.' }
}
$arguments = @('--no-defaults', "--basedir=`"$mysqlHome`"", "--datadir=`"$data`"", '--bind-address=127.0.0.1', "--port=$DatabasePort", '--mysqlx=OFF', '--console')
if (-not $alreadyRunning) {
    $process = Start-Process -FilePath $mysqld -ArgumentList $arguments -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $runtime 'mysql.out.log') -RedirectStandardError (Join-Path $runtime 'mysql.err.log')
    Set-Content -LiteralPath $pidFile -Value $process.Id
}
for ($attempt = 0; $attempt -lt 60; $attempt++) {
    if (Test-TcpPort $DatabasePort) { break }
    if ($process.HasExited) { throw 'MySQL stopped. Read .runtime/mysql.err.log.' }
    Start-Sleep -Milliseconds 500
}
if (-not (Test-TcpPort $DatabasePort)) { throw 'MySQL startup timed out. Read .runtime/mysql.err.log.' }
if (-not (Test-Path -LiteralPath $admin)) {
    $rootPassword = [Guid]::NewGuid().ToString('N')
    $appPassword = [Guid]::NewGuid().ToString('N')
    $bootstrap = "ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword'; CREATE USER 'eventplanner'@'127.0.0.1' IDENTIFIED BY '$appPassword';"
    & $mysql '--no-defaults' '--protocol=TCP' '--host=127.0.0.1' "--port=$DatabasePort" '--user=root' '--default-character-set=utf8mb4' '-e' $bootstrap
    if ($LASTEXITCODE -ne 0) { throw 'Could not create local database credentials.' }
    [IO.File]::WriteAllText($admin, "[client]`nhost=127.0.0.1`nport=$DatabasePort`nuser=root`npassword=$rootPassword`nprotocol=TCP`ndefault-character-set=utf8mb4`n", [Text.UTF8Encoding]::new($false))
    $url = "jdbc:mysql://127.0.0.1:$DatabasePort/eventplanner?connectTimeout=5000&socketTimeout=10000&characterEncoding=UTF-8&sslMode=DISABLED&allowPublicKeyRetrieval=true"
    [IO.File]::WriteAllText((Join-Path $ProjectRoot 'config\database.properties'), "db.url=$url`ndb.user=eventplanner`ndb.password=$appPassword`n", [Text.UTF8Encoding]::new($false))
}
if (-not (Test-Path -LiteralPath $admin)) { throw 'Project MySQL administrator configuration is missing. Do not delete .runtime without backing up the database.' }
$schema = [IO.File]::ReadAllText((Join-Path $ProjectRoot 'database\schema.sql'), [Text.Encoding]::UTF8)
$schema = (($schema -split '\r?\n') | Where-Object { $_ -notmatch '^\s*--' }) -join ' '
& $mysql "--defaults-extra-file=$admin" '-e' $schema
if ($LASTEXITCODE -ne 0) { throw 'Schema initialization failed.' }
& $mysql "--defaults-extra-file=$admin" '-e' "GRANT SELECT, UPDATE ON eventplanner.suppliers TO 'eventplanner'@'127.0.0.1'; SELECT COUNT(*) AS supplier_count FROM eventplanner.suppliers;"
if ($LASTEXITCODE -ne 0) { throw 'Could not grant application database access.' }
Write-Host "MySQL ready on 127.0.0.1:$DatabasePort. Six demonstration suppliers are available."
