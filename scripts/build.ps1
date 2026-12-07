. "$PSScriptRoot\common.ps1"
$java = Get-JavaExecutable
$env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $java)
$maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if (-not $maven) { throw 'Maven 3.8+ is required. Install Maven and add its bin directory to PATH, or open pom.xml in IntelliJ.' }
Push-Location $ProjectRoot
try { & $maven.Source '-B' 'clean' 'package'; if ($LASTEXITCODE -ne 0) { throw 'Maven build failed.' } }
finally { Pop-Location }
