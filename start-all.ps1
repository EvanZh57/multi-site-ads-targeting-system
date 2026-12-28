# Start all 6 services (SSO / E-commerce / Ad-platform / News / Weibo / Douyin)
$root = $PSScriptRoot
Set-Location $root

$jars = @(
  "sso\target\sso-1.0.0.jar",
  "adplatform\target\adplatform-1.0.0.jar",
  "ecommerce\target\ecommerce-1.0.0.jar",
  "media-news\target\media-news-1.0.0.jar",
  "media-weibo\target\media-weibo-1.0.0.jar",
  "media-douyin\target\media-douyin-1.0.0.jar"
)

$logDir = Join-Path $root "logs"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

foreach ($j in $jars) {
  $name = ($j -split '\\')[0]
  $jar = Join-Path $root $j
  if (-not (Test-Path $jar)) { Write-Host "MISSING $jar - run build.ps1 first" ; continue }
  Start-Process -FilePath "java" -ArgumentList "-jar `"$jar`"" -WorkingDirectory $root `
    -RedirectStandardOutput (Join-Path $logDir "$name.log") `
    -RedirectStandardError (Join-Path $logDir "$name.err.log") `
    -WindowStyle Minimized
  Write-Host "Started $name"
}

Write-Host ""
Write-Host "All services started. URLs:"
Write-Host "  SSO          http://localhost:8080"
Write-Host "  E-commerce   http://localhost:8081"
Write-Host "  Ad-platform  http://localhost:8082"
Write-Host "  News         http://localhost:8083"
Write-Host "  Weibo        http://localhost:8084"
Write-Host "  Douyin       http://localhost:8085"
