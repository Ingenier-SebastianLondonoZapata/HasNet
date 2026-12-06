@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0publicar-version.ps1" %*
echo.
pause
