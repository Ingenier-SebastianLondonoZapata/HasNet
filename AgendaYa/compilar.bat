@echo off
setlocal
set "JDK21="
for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-21*") do set "JDK21=%%~fD"
if not defined JDK21 (
    echo No se encontro el JDK 21 en C:\Program Files\Eclipse Adoptium
    exit /b 1
)
set "JAVA_HOME=%JDK21%"
call "%~dp0gradlew.bat" %*
