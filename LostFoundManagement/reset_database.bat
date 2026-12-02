@echo off
setlocal
cd /d "%~dp0"

echo ========================================================
echo Campus Lost and Found - Reset Database
echo ========================================================
echo.

REM Attempt to start MySQL80 service
echo [1/3] Ensuring MySQL Service is running...
net start MySQL80 >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo Note: If MySQL service was stopped, please ensure it is running in Services or Task Manager.
)

set MYSQL_BIN="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist %MYSQL_BIN% (
    set MYSQL_BIN=mysql
)

echo [2/3] Importing clean database schema and demonstration data...
%MYSQL_BIN% -u root -pekh1amm26k < "database\lost_found_db.sql"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================================
    echo [SUCCESS] Database cleared and new data loaded!
    echo ========================================================
    echo  - 1 Administrator account (admin@college.edu / admin123)
    echo  - 6 Registered Students   (student123)
    echo  - 16 Realistic Lost and Found items across all categories
    echo  - 4 Ownership Claims with complete audit history
    echo ========================================================
) else (
    echo.
    echo [ERROR] Failed to import database.
    echo Please make sure the MySQL service is started (Right-click Task Manager -> Services -> Start MySQL80).
)

echo.
pause
endlocal
