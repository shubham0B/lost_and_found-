@echo off
setlocal
cd /d "%~dp0"
echo ========================================================
echo Launching Campus Lost and Found Management System...
echo ========================================================

REM Check if compiled classes exist
if not exist "bin\main\Main.class" (
    echo Binaries not found. Running compilation first...
    call compile.bat
)

set JAVA_CMD=java
if exist "C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot\bin\java.exe" (
    set JAVA_CMD="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot\bin\java.exe"
)

echo Starting FindIt Desktop Application...
%JAVA_CMD% -cp "bin;lib/*" main.Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with code %ERRORLEVEL%.
    pause
)

endlocal
