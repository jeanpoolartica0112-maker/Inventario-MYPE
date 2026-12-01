# Validación del 30/11/2026
El backend empaquetado en dist/mypeinventario.war arrancó en el puerto 3000 con Java 17.
Se comprobó HTTP 200 para la interfaz original y HTTP 201 con Location para registrar un producto; el producto apareció en el listado. Se midieron 20 consultas por ruta, 60 en total.
El WAR usa bibliotecas del segundo avance y clases actualizadas; el compilador devolvió una excepción de acceso al cerrar el archivo de biblioteca, pero se comprobó el bytecode actualizado y el comportamiento HTTP real.
Maven no pudo descargar su POM padre por restricciones de red. La suite JUnit no se ejecutó.
El frontend JSF sigue pendiente de resolución de dependencias y ejecución.
