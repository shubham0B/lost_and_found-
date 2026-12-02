@echo off
setlocal
cd /d "%~dp0"
echo ========================================================
echo Compiling Campus Lost and Found Management System...
echo ========================================================
powershell -ExecutionPolicy Bypass -File "%~dp0build.ps1"
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Build failed.
    pause
    exit /b %ERRORLEVEL%
)
endlocal
