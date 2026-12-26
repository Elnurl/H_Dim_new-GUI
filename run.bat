@echo off
setlocal EnableExtensions
cd /d "%~dp0"

call :find_jdk
if not defined JAVAC (
  echo JDK tapilmadi. Evvel JDK 17 ve ya daha yenisini qurasdirin.
  echo Qurasdiricini ishe salmaq ucun:
  echo   msiexec /i "%%TEMP%%\microsoft-jdk-21.msi" ADDLOCAL=FeatureMain,FeatureEnvironment,FeatureJarFileRunWith,FeatureJavaHome
  echo Sonra bu pencereni baglayib yeniden run.bat ishe salin.
  exit /b 1
)

echo JDK: %JAVAC%

if not exist out mkdir out
"%JAVAC%" -encoding UTF-8 -d out src\az\hdimension\*.java
if errorlevel 1 exit /b 1

xcopy /E /I /Y resources\* out\ >nul
"%JAVA%" -cp out az.hdimension.HDimensionApp
exit /b %ERRORLEVEL%

:find_jdk
set "JAVAC="
set "JAVA="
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
  for %%i in ("%JAVAC%") do set "JAVA=%%~dpijava.exe"
)
exit /b 0

:scan_jdk
if not exist "%~1" exit /b 0
for /f "delims=" %%i in ('dir /s /b "%~1\javac.exe" 2^>nul') do (
  if not defined JAVAC set "JAVAC=%%i"
)
exit /b 0
