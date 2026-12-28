# Build all modules (needs Maven; uses IDEA bundled Maven if present, else mvn on PATH)
$root = $PSScriptRoot
Set-Location $root
$ideaMvn = "D:\IntelliJ IDEA 2025.2.2\plugins\maven\lib\maven3\bin\mvn.cmd"
if (Test-Path $ideaMvn) { $mvn = $ideaMvn } else { $mvn = "mvn" }
& $mvn -f "$root\pom.xml" -DskipTests -B install
if ($LASTEXITCODE -eq 0) { Write-Host "BUILD SUCCESS" } else { Write-Host "BUILD FAILED" }
