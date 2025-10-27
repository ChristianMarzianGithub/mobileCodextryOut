$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$repoRoot = Split-Path -Parent $scriptDir
$wrapperJar = Join-Path $repoRoot 'gradle/wrapper/gradle-wrapper.jar'
$propertiesFile = Join-Path $repoRoot 'gradle/wrapper/gradle-wrapper.properties'

if (Test-Path -Path $wrapperJar) {
    exit 0
}

if (-not (Test-Path -Path $propertiesFile)) {
    Write-Error "Gradle wrapper properties not found at $propertiesFile"
}

$distributionLine = (Get-Content -Path $propertiesFile | Where-Object { $_ -match '^distributionUrl=' } | Select-Object -First 1)
if (-not $distributionLine) {
    Write-Error "Unable to determine distributionUrl from $propertiesFile"
}
$distributionUrl = $distributionLine.Substring($distributionLine.IndexOf('=') + 1).Replace('\', '')

$tempZip = [System.IO.Path]::Combine([System.IO.Path]::GetTempPath(), "gradle-" + [System.Guid]::NewGuid().ToString() + '.zip')
$tempDir = [System.IO.Path]::Combine([System.IO.Path]::GetTempPath(), "gradle-" + [System.Guid]::NewGuid().ToString())

try {
    Invoke-WebRequest -Uri $distributionUrl -OutFile $tempZip -UseBasicParsing | Out-Null
    Expand-Archive -Path $tempZip -DestinationPath $tempDir -Force
    $jarSource = Get-ChildItem -Path $tempDir -Recurse -Filter 'gradle-wrapper.jar' | Select-Object -First 1
    if (-not $jarSource) {
        Write-Error "gradle-wrapper.jar not found in the downloaded distribution."
    }

    $wrapperDir = Split-Path -Parent $wrapperJar
    if (-not (Test-Path -Path $wrapperDir)) {
        New-Item -ItemType Directory -Path $wrapperDir | Out-Null
    }

    Copy-Item -Path $jarSource.FullName -Destination $wrapperJar -Force
} finally {
    if (Test-Path -Path $tempZip) {
        Remove-Item -Path $tempZip -Force -ErrorAction SilentlyContinue
    }
    if (Test-Path -Path $tempDir) {
        Remove-Item -Path $tempDir -Recurse -Force -ErrorAction SilentlyContinue
    }
}
