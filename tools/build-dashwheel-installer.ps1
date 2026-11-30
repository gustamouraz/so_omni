$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$project = Join-Path $PSScriptRoot 'dashwheel-installer'
$output = Join-Path $repo 'output\dashwheel-installer'
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
if (-not (Test-Path -LiteralPath (Join-Path $sdk 'platforms'))) { throw "Android SDK não encontrado em: $sdk" }
$env:ANDROID_HOME = $sdk

Push-Location $project
try {
    gradle --no-daemon :app:assembleDebug
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
} finally {
    Pop-Location
}

New-Item -ItemType Directory -Force -Path $output | Out-Null
$apk = Join-Path $project 'app\build\outputs\apk\debug\app-debug.apk'
$destination = Join-Path $output 'instalar-dashwheel.apk'
Copy-Item -LiteralPath $apk -Destination $destination -Force
Get-FileHash -Algorithm SHA256 -LiteralPath $destination | ForEach-Object {
    '{0}  instalar-dashwheel.apk' -f $_.Hash.ToLowerInvariant()
} | Set-Content -LiteralPath (Join-Path $output 'SHA256SUMS')
Write-Host "Instalador gerado: $destination"
