@echo off
setlocal enabledelayedexpansion

:: 1. 设置窗口标题和默认颜色
title Arcadium Obfuscation Pipeline
color 07

:: 2. 初始化日志文件
set "LOG_FILE=obfuscation_debug.log"
echo ========================================= > "%LOG_FILE%"
echo [Debug] Build started at %DATE% %TIME% >> "%LOG_FILE%"
echo ========================================= >> "%LOG_FILE%"

call :log "Starting Arcadium Obfuscation Pipeline..."
echo.

:: ---------------------------------------------------------
call :log "[1/4] Building Arcadium..."
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
call :log "Using JAVA_HOME: !JAVA_HOME!"

:: 记录 Gradle 的详细输出到日志文件
echo [Debug] Running gradle build... >> "%LOG_FILE%"
call gradlew build -x test --no-daemon >> "%LOG_FILE%" 2>&1

if !errorlevel! neq 0 (
    call :error "Gradle build failed! Exit code: !errorlevel!"
    exit /b !errorlevel!
)
call :log "Gradle build completed."
echo.

:: ---------------------------------------------------------
call :log "[2/4] Running Allatori Obfuscator..."
set "JAVA8=C:\Program Files\Java\jdk1.8.0_202\bin\java.exe"
call :log "Using Java 8 for Allatori: !JAVA8!"

:: 记录 Allatori 输出到日志文件
"!JAVA8!" -jar D:\deobf\Allatori-9.8-Demo\lib\allatori.jar allatori.xml >> "%LOG_FILE%" 2>&1

if not exist "build\libs\Arcadium-allatori.jar" (
    call :error "Allatori failed to generate the obfuscated jar (Arcadium-allatori.jar not found)!"
    exit /b 1
)
call :log "Allatori obfuscation completed."
echo.

:: ---------------------------------------------------------
call :log "[3/4] Running BytecodeVM..."
set "JAVA21=C:\Program Files\Java\jdk-21.0.10\bin\java.exe"
call :log "Using Java 21 for BytecodeVM: !JAVA21!"

:: 记录 BytecodeVM 输出到日志文件
"!JAVA21!" -jar BytecodeVM-2.0.3.jar --config bytecodevm_config.yml >> "%LOG_FILE%" 2>&1

if not exist "build\libs\Arcadium-obf.jar" (
    call :error "BytecodeVM failed to generate the virtualized jar (Arcadium-obf.jar not found)!"
    exit /b 1
)
call :log "BytecodeVM virtualization completed."
echo.

:: ---------------------------------------------------------
call :log "[4/4] Cleaning up intermediate files..."
if exist "build\libs\Arcadium-073026.jar" (
    del /f /q "build\libs\Arcadium-073026.jar"
    call :log "Removed intermediate file: Arcadium-073026.jar"
)
if exist "build\libs\Arcadium-allatori.jar" (
    del /f /q "build\libs\Arcadium-allatori.jar"
    call :log "Removed intermediate file: Arcadium-allatori.jar"
)
echo.

:: ---------------------------------------------------------
:: 成功结束
color 0A
call :log "[5/5] Double Obfuscation Pipeline Completed Successfully!"
call :log "Final Output: build\libs\Arcadium-obf.jar"
echo.
echo =========================================
echo Pipeline finished successfully. 
echo Detailed logs saved to: %~dp0%LOG_FILE%
echo =========================================
pause
exit /b 0

:: =========================================================
:: 函数：打印常规日志（同时写入控制台和文件）
:log
echo [%TIME:~0,8%] %~1
echo [%TIME:~0,8%] %~1 >> "%LOG_FILE%"
goto :eof

:: =========================================================
:: 函数：打印错误日志并暂停（触发时窗口变红）
:error
color 0C
echo.
echo [ERROR] %~1
echo [%TIME:~0,8%] [ERROR] %~1 >> "%LOG_FILE%"
echo.
echo =========================================
echo A critical error occurred!
echo Please check "%~dp0%LOG_FILE%" for detailed error messages.
echo =========================================
pause
goto :eof