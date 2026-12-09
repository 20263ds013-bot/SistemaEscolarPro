@echo off
setlocal
cd /d "%~dp0"
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle no esta en PATH. Abre esta carpeta en Android Studio y compila desde Build APK(s).
  pause
  exit /b 1
)
gradle --no-daemon assembleDebug
if errorlevel 1 goto error
echo APK: app\build\outputs\apk\debug\app-debug.apk
pause
exit /b 0
:error
echo No se pudo compilar el APK. Revisa Gradle, JDK 17 y Android SDK 35.
pause
exit /b 1
