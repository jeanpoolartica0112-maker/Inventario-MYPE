# Pruebas de rendimiento y seguridad

Requisitos: Node 18 o superior y el backend en ejecución.

```bash
cd pruebas
# Windows PowerShell:  $env:BASE_URL="http://localhost:8080/mypeinventario"
node rendimiento.mjs      # genera InformePruebaRendimiento.html y resultados_rendimiento.json
node seguridad.mjs        # genera InformePruebaSeguridad.html y resultados_seguridad.json
```
Abrir cada `.html` en Chrome y usar **Imprimir → Guardar como PDF** para obtener `InformePruebaRendimiento.pdf` e `InformePruebaSeguridad.pdf`.

Variables opcionales: `BASE_URL`, `DEMO_EMAIL`, `DEMO_PASSWORD`.
Nota: las pruebas de seguridad crean un producto de prueba (S10); ejecutarlas sobre la base de demostración.
