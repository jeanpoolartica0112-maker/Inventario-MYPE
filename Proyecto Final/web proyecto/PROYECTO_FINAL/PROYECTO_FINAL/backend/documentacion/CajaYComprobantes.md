# Caja y comprobantes académicos
El punto de venta permite registrar efectivo, tarjeta, Yape y Plin. Se seleccionan productos y cantidades, opcionalmente se indica el cliente, y se elige el medio de pago.
- Efectivo: importe recibido, validación en el servidor y cálculo del vuelto.
- Tarjeta, Yape y Plin: pago simulado con una referencia y confirmación explícita. No se piden datos bancarios ni de tarjeta. Los QR contienen texto de demostración, no son códigos de transferencia.
- Al confirmar, el backend calcula el total con precios de la base, valida stock, registra el vendedor, emite identificador único de comprobante, guarda la venta y el comprobante interno y actualiza inventario en una transacción.
- Se muestra el comprobante inmediatamente y se puede imprimir o guardar como PDF desde el diálogo del navegador. Desde Historial se puede volver a abrir.
- El administrador tiene resumen de ingresos por medio de pago.
El comprobante es académico, no fiscal; no constituye una boleta electrónica SUNAT ni acredita un cargo bancario real.
Pruebas realizadas: cuatro ventas de S/ 39.90 cada una; efectivo con vuelto S/ 10.00; comprobantes diferentes; stock 12 a 8; QR de Yape y Plin accesibles. Consultar evidencia-pagos.json. La versión JSF fue actualizada, pero no se ejecutó por el bloqueo de dependencias Maven.
Verificación adicional en el navegador: cajero de prueba eligió Yape, simuló un pago, confirmó la venta y apareció el comprobante interno con opción de imprimir/guardar PDF.
