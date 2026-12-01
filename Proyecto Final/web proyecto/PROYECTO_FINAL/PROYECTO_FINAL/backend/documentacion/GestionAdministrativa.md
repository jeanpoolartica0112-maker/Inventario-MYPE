# Mejoras de gestión administrativa
- Reportes de ventas por día, mes, rango y empleado. El administrador ve total, ticket promedio, gráficos por día, método de pago y empleado, detalle de ventas y exportaciones Excel (.xlsx) y PDF.
- Clientes: alta, edición, activación y desactivación. Los empleados solo reciben nombres de clientes activos para selección en punto de venta.
- Proveedores: alta y edición de razón social, categoría y contacto.
- Compras: proveedor, producto SKU, cantidad, costo unitario y medio de pago; genera entrada de inventario en la misma transacción. No se procesa cobro real.
- Cierre de caja: saldo inicial + ventas en efectivo - compras en efectivo = efectivo esperado. Compara con dinero contado, guarda diferencia y estado. El cierre restringe ventas y compras en la fecha; solo el administrador puede reabrirlo. Las fechas usan America/Lima.
- Exportación directa en formatos estándar OOXML y PDF; solo para administrador. Las exportaciones respetan el filtro de fechas y empleado.
Pruebas: alta y edición de cliente/proveedor, compra de 2 unidades con costo total S/20, stock 12 a 14, venta de S/39.90 (stock 13), reporte con el total correcto, cierre con apertura S/50, esperado S/69.90, contado S/70 y diferencia S/0.10, bloqueo de venta durante cierre y reapertura. Excel abierto con openpyxl y PDF leído con pypdf. La pantalla de reportes, gráficos y cierre fue comprobada en navegador.
Los ejemplos de reportes contienen datos sintéticos. Las mejoras avanzadas están en la interfaz HTML/JavaScript; el backend REST es reutilizable por JSF. El módulo JSF anterior sigue pendiente de prueba por las dependencias Maven.
