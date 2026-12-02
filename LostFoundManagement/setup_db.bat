@echo off
setlocal
echo ========================================================
echo MySQL Database Setup - Lost and Found Management System
echo ========================================================
echo This script will import database\lost_found_db.sql into MySQL.
echo Database: lost_found_db
echo.
set /p MYSQL_USER=Enter MySQL Username (default: root): 
if "%MYSQL_USER%"=="" set MYSQL_USER=root

echo Importing database schema and sample data...
mysql -u %MYSQL_USER% -p < database\lost_found_db.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Database 'lost_found_db' created and seeded successfully!
    echo Default Admin: admin@college.edu / admin123
    echo Sample Student: rahul.sharma@college.edu / student123
) else (
    echo.
    echo [ERROR] Failed to import database. Ensure MySQL service is running
    echo and your credentials are correct.
)
pause
endlocal
