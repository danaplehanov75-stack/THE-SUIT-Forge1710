@echo off
setlocal
title THE SUIT - Minecraft Forge 1.7.10 Builder
cd /d "%~dp0"

echo ==========================================
echo       THE SUIT - Forge 1.7.10
echo ==========================================
echo.

if not defined JAVA_HOME (
  echo [ERROR] JAVA_HOME is not set.
  echo Install a 64-bit JDK 8 and set JAVA_HOME to its folder.
  echo Example: C:\Program Files\Java\jdk1.8.0_XXX
  pause
  exit /b 1
)

if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo [ERROR] javac.exe was not found in JAVA_HOME.
  echo JAVA_HOME must point to a JDK 8 folder, not a JRE.
  pause
  exit /b 1
)

set "PATH=%JAVA_HOME%\bin;%PATH%"
echo Java compiler:
"%JAVA_HOME%\bin\javac.exe" -version
echo.

if exist "gradlew.bat" (
  set "GRADLE_CMD=gradlew.bat"
) else (
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo [ERROR] Gradle was not found and gradlew.bat is missing.
    echo Install a Gradle version compatible with ForgeGradle 1.2,
    echo or add a Gradle wrapper to this project.
    pause
    exit /b 1
  )
  set "GRADLE_CMD=gradle"
)

echo [1/2] Preparing Minecraft Forge workspace...
call %GRADLE_CMD% setupDecompWorkspace
if errorlevel 1 (
  echo.
  echo [ERROR] setupDecompWorkspace failed.
  pause
  exit /b 1
)

echo.
echo [2/2] Building THE SUIT...
call %GRADLE_CMD% build
if errorlevel 1 (
  echo.
  echo [ERROR] Build failed. Read the error messages above.
  pause
  exit /b 1
)

echo.
echo ==========================================
echo BUILD SUCCESSFUL!
echo JAR location: build\libs\
echo ==========================================
explorer "%CD%\build\libs"
pause
