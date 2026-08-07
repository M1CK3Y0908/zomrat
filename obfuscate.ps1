$ErrorActionPreference = "Stop"

Write-Host "[1/4] Building Arcadium..." -ForegroundColor Cyan
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
./gradlew build -x test --no-daemon

Write-Host "`n[2/4] Running Allatori Obfuscator..." -ForegroundColor Cyan
& "C:\Program Files\Java\jdk1.8.0_202\bin\java.exe" -jar D:\deobf\Allatori-9.8-Demo\lib\allatori.jar allatori.xml

if (!(Test-Path "build/libs/Arcadium-073026-allatori.jar")) {
    Write-Error "Allatori failed to generate the obfuscated jar!"
    exit 1
}

Write-Host "`n[3/4] Running BytecodeVM..." -ForegroundColor Cyan
& "C:\Program Files\Java\jdk-21.0.10\bin\java.exe" -jar BytecodeVM-1.4.0.jar --config bytecodevm_config.json

if (!(Test-Path "build/libs/Arcadium.jar")) {
    Write-Error "BytecodeVM failed to generate the virtualized jar!"
    exit 1
}

Write-Host "`n[4/4] Cleaning up intermediate files..." -ForegroundColor Cyan
if (Test-Path "build/libs/Arcadium-073026.jar") { Remove-Item "build/libs/Arcadium-073026.jar" -Force }
if (Test-Path "build/libs/Arcadium-073026-allatori.jar") { Remove-Item "build/libs/Arcadium-073026-allatori.jar" -Force }
if (Test-Path "build/libs/Arcadium-073026-obf.jar") { Remove-Item "build/libs/Arcadium-073026-obf.jar" -Force }

Write-Host "`n[5/5] Double Obfuscation Pipeline Completed Successfully!" -ForegroundColor Green
Write-Host "Final Output: build/libs/Arcadium.jar" -ForegroundColor Green
