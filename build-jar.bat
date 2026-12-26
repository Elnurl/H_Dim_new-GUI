@echo off
setlocal EnableExtensions
cd /d "%~dp0"

call :find_jdk
if not defined JAVAC (
  echo JDK tapilmadi. Evvel JDK 17 ve ya daha yenisini qurasdirin.
  exit /b 1
)

if exist build rmdir /S /Q build
mkdir build\classes
if not exist dist mkdir dist

"%JAVAC%" -encoding UTF-8 -d build\classes src\az\hdimension\*.java
if errorlevel 1 exit /b 1

xcopy /E /I /Y resources\* build\classes\ >nul
> build\manifest.txt echo Main-Class: az.hdimension.HDimensionApp
"%JAR%" --create --file dist\h-dimension.jar --manifest build\manifest.txt -C build\classes .
if errorlevel 1 exit /b 1

echo Hazirdir: dist\h-dimension.jar
exit /b 0

:find_jdk
set "JAVAC="
set "JAR="
where javac >nul 2>nul
if not errorlevel 1 (
  for /f "delims=" %%i in ('where javac') do (
    if not defined JAVAC set "JAVAC=%%i"
  )
)
if not defined JAVAC call :scan_jdk "%ProgramFiles%\Microsoft"
if not defined JAVAC call :scan_jdk "%ProgramFiles%\Java"
if not defined JAVAC call :scan_jdk "%ProgramFiles%\Eclipse Adoptium"
if not defined JAVAC call :scan_jdk "%ProgramFiles%\Amazon Corretto"
if not defined JAVAC if defined ProgramFiles(x86) call :scan_jdk "%ProgramFiles(x86)%\Microsoft"
if not defined JAVAC if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if defined JAVAC (
  for %%i in ("%JAVAC%") do set "JAR=%%~dpijar.exe"
)
exit /b 0

:scan_jdk
if not exist "%~1" exit /b 0
for /f "delims=" %%i in ('dir /s /b "%~1\javac.exe" 2^>nul') do (
  if not defined JAVAC set "JAVAC=%%i"
)
exit /b 0
