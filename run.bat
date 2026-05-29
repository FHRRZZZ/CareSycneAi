@echo off
echo ====================================================
echo   CareSync AI - Sistem Manajemen Klinik dan Asisten AI 🤖
echo ====================================================
echo.
echo [1/2] Mengompilasi kode sumber Java...
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib\*" -d bin src\com\klinik\database\*.java src\com\klinik\dokter\*.java src\com\klinik\pasien\*.java src\com\klinik\janjitemu\*.java src\com\klinik\rekammedis\*.java src\com\klinik\ai\*.java src\com\klinik\ui\*.java src\com\klinik\ui\panel\*.java src\com\klinik\Main.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Kompilasi GAGAL! Silakan periksa pesan error di atas.
    pause
    exit /b %errorlevel%
)

echo [2/2] Menjalankan Aplikasi CareSync AI...
java -cp "bin;lib\*" com.klinik.Main
if %errorlevel% neq 0 (
    echo.
    echo [INFO] Aplikasi telah ditutup atau berhenti dengan kode error: %errorlevel%
)
echo.
pause
