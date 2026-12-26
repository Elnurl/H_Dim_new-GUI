@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo JDK tapilmadi. Evvel JDK 17 ve ya daha yenisini qurasdirin.
  echo Sonra bu pencereni baglayib yeniden run.bat ishe salin.
  exit /b 1
)

if not exist out mkdir out
javac -encoding UTF-8 -d out src\az\hdimension\*.java
if errorlevel 1 exit /b 1

xcopy /E /I /Y resources\* out\ >nul
java -cp out az.hdimension.HDimensionApp
