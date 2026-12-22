@echo off
if not exist out (
    call build.bat
    if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%
)
java -cp "out;lib/mysql-connector-j-9.1.0.jar;lib/flatlaf-3.5.4.jar" com.keuangan.Main
