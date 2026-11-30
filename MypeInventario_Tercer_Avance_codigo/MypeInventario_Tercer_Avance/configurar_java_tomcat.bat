@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0configuracion-tomcat\configurar-java.ps1"
if errorlevel 1 (
 echo No se completo la configuracion. Consulta docs\TOMCAT_XAMPP_INTELLIJ.md
 pause
 exit /b 1
)
pause
