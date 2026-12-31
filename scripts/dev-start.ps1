$ErrorActionPreference = 'Stop'
Set-Location "$PSScriptRoot/.."
if (!(Test-Path "$env:JAVA_HOME\bin\java.exe") -or !(Test-Path "$env:JAVA_HOME\lib\security\cacerts")) {
    $env:JAVA_HOME = Split-Path (Split-Path (Get-Command java.exe).Source)
}
docker compose up -d --wait
if ($LASTEXITCODE) { exit $LASTEXITCODE }
.\gradlew.bat bootRun --args=--spring.profiles.active=local
exit $LASTEXITCODE
