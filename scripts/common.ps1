$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
function Get-JavaExecutable {
    param([string]$Name = 'java.exe')
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += Join-Path $env:JAVA_HOME "bin\$Name" }
    $onPath = Get-Command $Name -ErrorAction SilentlyContinue
    if ($onPath) { $candidates += $onPath.Source }
    $programs = Join-Path $env:LOCALAPPDATA 'Programs'
    if (Test-Path -LiteralPath $programs) {
        Get-ChildItem -LiteralPath $programs -Directory -Filter 'IntelliJ IDEA*' | ForEach-Object {
            $candidates += Join-Path $_.FullName "jbr\bin\$Name"
        }
    }
    foreach ($candidate in $candidates) { if (Test-Path -LiteralPath $candidate) { return $candidate } }
    throw 'Java 17+ JDK was not found. Install a JDK and set JAVA_HOME.'
}
function Test-TcpPort {
    param([int]$Port, [string]$Hostname = '127.0.0.1')
    $socket = [Net.Sockets.TcpClient]::new()
    try { $task = $socket.ConnectAsync($Hostname, $Port); if (-not $task.Wait(300)) { return $false }; return $socket.Connected }
    catch { return $false } finally { $socket.Dispose() }
}
function Test-ListeningPort {
    param([int]$Port)
    # Inspect listeners without making a raw TCP connection: OCSF 2.12 expects
    # an ObjectStream handshake, so a connect-and-drop probe stops its listener.
    return @([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners() | Where-Object { $_.Port -eq $Port }).Count -gt 0
}
function Get-ProjectJar {
    $jar = Join-Path $ProjectRoot 'target\EventPlanner.jar'
    if (-not (Test-Path -LiteralPath $jar)) { & (Join-Path $PSScriptRoot 'build.ps1') | Out-Host }
    return $jar
}
function Get-AsciiProjectRoot {
    if ($ProjectRoot -notmatch '[^\x00-\x7F]') { return $ProjectRoot }
    $aliasParent = Join-Path $env:LOCALAPPDATA 'EventPlanner'
    $hash = [Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes($ProjectRoot))
    $aliasName = -join ($hash[0..5] | ForEach-Object { $_.ToString('x2') })
    $alias = Join-Path $aliasParent $aliasName
    New-Item -ItemType Directory -Path $aliasParent -Force | Out-Null
    if (-not (Test-Path -LiteralPath $alias)) { New-Item -ItemType Junction -Path $alias -Target $ProjectRoot | Out-Null }
    if ((Get-Item -LiteralPath $alias).Target -ne $ProjectRoot) { throw 'Runtime junction points to another project.' }
    return $alias
}
