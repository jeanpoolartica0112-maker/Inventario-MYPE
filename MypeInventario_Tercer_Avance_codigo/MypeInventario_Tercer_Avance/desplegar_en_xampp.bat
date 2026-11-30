@echo off
setlocal
cd /d "%~dp0"
echo Deten Tomcat en XAMPP antes de actualizar el proyecto.
echo Se copiara dist\mypeinventario.war a C:\xampp\tomcat\webapps.
pause
if not exist "C:\xampp\tomcat\webapps" (
 echo No existe C:\xampp\tomcat\webapps. Usa la copia manual indicada en la guia.
 pause
 exit /b 1
)
if not exist "%~dp0dist\mypeinventario.war" (
 echo No se encontro el WAR. Descomprime todo el ZIP antes de ejecutar este archivo.
 pause
 exit /b 1
)
copy /Y "%~dp0dist\mypeinventario.war" "C:\xampp\tomcat\webapps\mypeinventario.war"
if errorlevel 1 (
 echo No se pudo copiar el WAR. Comprueba permisos y que Tomcat este detenido.
 pause
 exit /b 1
)
echo Inicia Tomcat desde XAMPP y abre http://localhost:8080/mypeinventario/
echo Usuario: admin@mype.pe   Clave: Mype2026!
pause
