@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo No se encontro javac. Instala un JDK 17 o posterior y abre una nueva terminal.
  pause
  exit /b 1
)
if not exist build\classes mkdir build\classes
if not exist dist mkdir dist
(for /r src\main\java %%f in (*.java) do @echo "%%f") > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 goto error
if exist src\main\resources xcopy /e /i /y src\main\resources build\classes >nul
jar --create --file dist\SistemaEscolarPro.jar --main-class mx.sistemaescolarpro.Main -C build\classes .
if errorlevel 1 goto error
echo Compilacion correcta: dist\SistemaEscolarPro.jar
pause
exit /b 0
:error
echo Error al compilar. Comprueba que tienes JDK 17 o posterior.
pause
exit /b 1
