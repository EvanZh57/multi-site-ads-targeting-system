# Stop all project service processes
$names = @("sso-1.0.0.jar","adplatform-1.0.0.jar","ecommerce-1.0.0.jar",
           "media-news-1.0.0.jar","media-weibo-1.0.0.jar","media-douyin-1.0.0.jar")
$found = $false
Get-CimInstance Win32_Process -Filter "Name='java.exe'" | ForEach-Object {
  foreach ($n in $names) {
    if ($_.CommandLine -like "*$n*") {
      Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
      Write-Host "Stopped $n"
      $found = $true
      break
    }
  }
}
if (-not $found) { Write-Host "No running service processes" }
