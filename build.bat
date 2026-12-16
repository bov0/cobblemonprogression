@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: No encuentro Java. Instala Java 21 y vuelve a intentarlo.
  pause
  exit /b 1
)

if not exist "libs\Cobblemon.jar" (
  echo ERROR: Falta libs\Cobblemon.jar
  echo Copia ahi Cobblemon-fabric-1.8.4+1.21.1.jar y renombralo a Cobblemon.jar.
  pause
  exit /b 1
)

set GRADLE_VERSION=8.12.1
set TOOLS_DIR=%CD%\.tools
set GRADLE_HOME=%TOOLS_DIR%\gradle-%GRADLE_VERSION%
set ZIP=%TOOLS_DIR%\gradle-%GRADLE_VERSION%-bin.zip

if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"
  echo Descargando Gradle %GRADLE_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%ZIP%'"
  if errorlevel 1 (
    echo ERROR: No se pudo descargar Gradle. Comprueba tu conexion.
    pause
    exit /b 1
  )  
  echo Descomprimiendo Gradle...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%ZIP%' -DestinationPath '%TOOLS_DIR%' -Force"
  if errorlevel 1 (
    echo ERROR: No se pudo descomprimir Gradle.
    pause
    exit /b 1
  )
)

call "%GRADLE_HOME%\bin\gradle.bat" clean build
if errorlevel 1 (
  echo.
  echo ERROR: La compilacion ha fallado. Copia el error completo para revisarlo.
  pause
  exit /b 1
)

echo.
echo MOD COMPILADO: build\libs\cobbleverse-progression-0.1.4.jar
pause
