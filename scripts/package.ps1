. "$PSScriptRoot\common.ps1"
$jar = Get-ProjectJar
$output = Join-Path $ProjectRoot 'output'
New-Item -ItemType Directory -Path $output -Force | Out-Null
$archivePath = Join-Path $output 'G7_Assignment2_PartD.zip'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$stream = [IO.File]::Open($archivePath, [IO.FileMode]::Create)
$archive = [IO.Compression.ZipArchive]::new($stream, [IO.Compression.ZipArchiveMode]::Create, $false)
try {
    $paths = @('pom.xml','README.md','THIRD_PARTY.md','.gitignore','Start EventPlanner.cmd','Stop EventPlanner.cmd','config\database.properties.example','database\schema.sql','target\EventPlanner.jar')
    foreach ($folder in @('src','scripts')) {
        Get-ChildItem -LiteralPath (Join-Path $ProjectRoot $folder) -Recurse -File | ForEach-Object { $paths += $_.FullName.Substring($ProjectRoot.Length + 1) }
    }
    foreach ($relative in $paths) {
        $entryName = 'EventPlanner_Part_D_Group7/' + $relative.Replace('\','/')
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, (Join-Path $ProjectRoot $relative), $entryName, [IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally { $archive.Dispose() }
Write-Host "Created $archivePath"
