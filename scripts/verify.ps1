Set-Location "$PSScriptRoot/.."
.\gradlew.bat check jacocoTestReport
exit $LASTEXITCODE
