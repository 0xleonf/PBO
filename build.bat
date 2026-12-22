@echo off
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.1.0.jar;lib/flatlaf-3.5.4.jar" -d out ^
  src/com/keuangan/model/*.java ^
  src/com/keuangan/config/*.java ^
  src/com/keuangan/dao/*.java ^
  src/com/keuangan/util/*.java ^
  src/com/keuangan/ui/*.java ^
  src/com/keuangan/Main.java

if %ERRORLEVEL% equ 0 (
    echo Kompilasi berhasil! Jalankan run.bat untuk membuka aplikasi.
) else (
    echo Kompilasi gagal!
    exit /b %ERRORLEVEL%
)
