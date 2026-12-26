@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo JDK tapilmadi. Evvel JDK 17 ve ya daha yenisini qurasdirin.
  exit /b 1
)

if exist build rmdir /S /Q build
mkdir build\classes
if not exist dist mkdir dist

javac -encoding UTF-8 -d build\classes src\az\hdimension\*.java
if errorlevel 1 exit /b 1

xcopy /E /I /Y resources\* build\classes\ >nul
> build\manifest.txt echo Main-Class: az.hdimension.HDimensionApp
jar --create --file dist\h-dimension.jar --manifest build\manifest.txt -C build\classes .
if errorlevel 1 exit /b 1

echo Hazirdir: dist\h-dimension.jar
