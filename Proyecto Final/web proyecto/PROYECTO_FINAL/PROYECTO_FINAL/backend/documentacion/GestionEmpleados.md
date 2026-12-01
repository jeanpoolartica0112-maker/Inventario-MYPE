# Gestión de cuentas del personal

El administrador inicia sesión con su cuenta existente. En el menú **Empleados** selecciona **Crear cuenta**, registra nombre, correo y contraseña inicial (mínimo 8 caracteres) y guarda.
El empleado inicia sesión con su correo y contraseña; no se comparte la cuenta del administrador.

| Función | Administrador | Empleado |
|---|---|---|
| Crear/editar/desactivar empleados, restablecer contraseña | Sí | No |
| Consultar/registrar productos y variantes | Sí | Sí |
| Editar productos | Sí | No |
| Registrar movimientos y ventas | Sí | Sí |
| Ver historial y totales de todas las ventas | Sí | No |
| Ver historial y totales propios | Sí | Sí |
| Cambiar contraseña propia | Sí | Sí |

Las contraseñas se almacenan con PBKDF2-HMAC-SHA256 y una sal aleatoria por cuenta. El backend aplica los permisos en cada solicitud; la cuenta inactiva pierde acceso. Las ventas guardan el identificador y nombre del vendedor a modo de auditoría. Las ventas antiguas permanecen como "Sin asignar".
Las cuentas se guardan en la tabla usuario de H2. Los roles ADMIN y EMPLEADO son perfiles fijos. El sistema conserva el alcance de una MYPE/tienda.

El módulo HTML/JS completo está en el WAR backend. El módulo JSF también muestra el alta y listado de empleados al administrador; sigue pendiente verificarlo en ejecución, pues Maven no puede descargar sus dependencias en esta sesión.
## Verificación del módulo
Pruebas HTTP reales en el WAR (H2 en memoria, 30/11/2026): alta, inicio de sesión del empleado, registro de venta con vendedor asignado, listado de ventas limitado a su cuenta, listado administrativo global, edición, restablecimiento, desactivación. No se expuso el hash al cliente. Evidence: evidencia-empleados.json. JSF no se pudo probar en ejecución por bloqueo de Maven.
