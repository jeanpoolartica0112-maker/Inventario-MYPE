# MypeInventario · Frontend

Interfaz web de MypeInventario en **HTML, CSS y JavaScript** (sin frameworks). Consume la API REST del backend mediante `fetch` con sesión por cookie.

## Estructura
```
frontend/
├── Codigo/                 index.html, app.js, styles.css, server.mjs (servidor de desarrollo), build.mjs
├── documentacion/javadoc/  Documentación JSDoc de app.js
├── DiagramaClases.png      Diagrama de componentes (vistas, formularios, servicio API, estado)
├── InformePruebaEstaticaCodigo.pdf
├── InformePruebaRendimiento.pdf
└── InformePruebaSeguridad.pdf
```

## Vistas
Acceso, Resumen, Inventario (productos y variantes SKU), Movimientos, Punto de venta (carrito y comprobante), Historial de ventas y Alertas de reabastecimiento.

## Ejecución
1. Levantar el backend (ver `../backend/README.md`), normalmente en `http://localhost:8080/mypeinventario`.
2. Opción A: abrir directamente `http://localhost:8080/mypeinventario/` (el WAR ya incluye esta interfaz).
3. Opción B (desarrollo): con Node 18+,
```bash
cd Codigo
BACKEND_URL=http://localhost:8080/mypeinventario node server.mjs   # Windows PowerShell: $env:BACKEND_URL="..."; node server.mjs
```
y abrir `http://localhost:5173`.

Verificación de sintaxis: `npm run check`.

Usuario de demostración: `admin@mype.pe` / `Mype2026!`.
