@echo off
setlocal
cd /d "%~dp0"
for /d %%D in ("%~dp0..\runtimes\jdk*") do if exist "%%~fD\bin\java.exe" set "JAVA_HOME=%%~fD"
for /d %%D in ("%~dp0..\runtimes\apache-maven*") do if exist "%%~fD\bin\mvn.cmd" set "M2_HOME=%%~fD"
for /d %%D in ("%~dp0..\runtimes\apache-tomcat*") do if exist "%%~fD\bin\catalina.bat" set "CATALINA_HOME=%%~fD"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
set "MVN=mvn.cmd"
if defined M2_HOME set "MVN=%M2_HOME%\bin\mvn.cmd"
call "%MVN%" -B -f backend\Codigo\pom.xml clean test package javadoc:javadoc
if errorlevel 1 goto fail
call "%MVN%" -B -f frontend\Codigo\pom.xml clean package javadoc:javadoc
if errorlevel 1 goto fail
xcopy /E /I /Y frontend\Codigo\target\site\apidocs frontend\documentacion\javadoc
if not defined CATALINA_HOME goto done
copy /Y backend\Codigo\target\mypeinventario.war "%CATALINA_HOME%\webapps\mypeinventario.war"
copy /Y frontend\Codigo\target\mypeinventario-jsf.war "%CATALINA_HOME%\webapps\mypeinventario-jsf.war"
echo Abra http://localhost:8080/mypeinventario-jsf/
call "%CATALINA_HOME%\bin\catalina.bat" run
goto done
:fail
echo La compilacion fallo. Revisar mensaje de Maven.
:done
pause
