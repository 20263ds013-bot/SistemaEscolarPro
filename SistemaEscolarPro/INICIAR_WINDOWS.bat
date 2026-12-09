@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo No se encontro Java en el PATH.
  echo Instala Java 17 o posterior y abre una nueva ventana de CMD.
  echo Puedes comprobarlo con: java -version
  pause
  exit /b 1
)
if not exist "dist\SistemaEscolarPro.jar" (
  echo No se encontro dist\SistemaEscolarPro.jar.
  echo Ejecuta BUILD_WINDOWS.bat para compilar el proyecto.
  pause
  exit /b 1
)
echo Iniciando Sistema Escolar Pro 3.5.0...
java -Djava.awt.headless=false -Xms64m -Xmx512m -jar "dist\SistemaEscolarPro.jar"
if errorlevel 1 (
  echo.
  echo El sistema termino con un error. Revisa Java y los permisos de usuario.
  pause
)
endlocal
