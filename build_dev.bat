@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
call gradlew assemble
copy /Y build\libs\Arcadium-073026.jar C:\Users\93593\Desktop\.minecraft\versions\PVP\mods\dev_noobf.jar
