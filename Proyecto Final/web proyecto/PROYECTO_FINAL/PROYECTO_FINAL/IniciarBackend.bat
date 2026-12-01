@echo off
setlocal
cd /d "%~dp0"
set "JAVAEXE=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVAEXE=%JAVA_HOME%\bin\java.exe"
for /d %%D in ("%~dp0..\runtimes\jdk*") do if exist "%%~fD\bin\java.exe" set "JAVAEXE=%%~fD\bin\java.exe"
"%JAVAEXE%" -jar "%~dp0backend\dist\mypeinventario.war" --server.address=127.0.0.1 --server.port=3010 "--spring.datasource.url=jdbc:h2:file:./data/mypeinventario;DB_CLOSE_ON_EXIT=FALSE" "--app.allowed-origins=http://localhost:3010,http://127.0.0.1:3010"
pause
