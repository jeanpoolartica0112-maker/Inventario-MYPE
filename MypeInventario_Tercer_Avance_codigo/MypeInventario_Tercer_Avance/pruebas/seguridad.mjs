// Pruebas de seguridad (caja negra) sobre la API de MypeInventario. Uso: node seguridad.mjs
import { writeFileSync } from 'node:fs';
import { BASE, login, llamar, paginaHtml, esc, cookiesDe, CLIENT } from './comun.mjs';

const resultados = [];
const prueba = (id, categoria, descripcion, estado, evidencia) => { resultados.push({ id, categoria, descripcion, estado, evidencia }); console.log(`${estado.padEnd(6)} ${id} ${descripcion}`); };
const OK = 'Pasa', FALLA = 'Falla', OBS = 'Observación';

const { res: r0, cookie } = await login();
if (r0.status !== 200) { console.error('No se pudo iniciar sesión. ¿Está el servidor encendido?'); process.exit(1); }

let COMERCIANTE = null;
try { COMERCIANTE = JSON.parse((await llamar('/api/comerciantes', { cookie })).texto)[0]?.id; } catch { /* sin tienda */ }

// S01 acceso sin autenticación
for (const ruta of ['/api/productos', '/api/ventas', '/api/movimientos', '/api/dashboard']) {
  const r = await llamar(ruta);
  prueba('S01', 'Control de acceso', `Acceso sin sesión a ${ruta}`, r.res.status === 401 ? OK : FALLA, `HTTP ${r.res.status}`);
}
// S02 escritura sin cabecera anti-CSRF
{ const r = await fetch(BASE + '/api/productos', { method: 'POST', headers: { 'Content-Type': 'application/json', Cookie: cookie }, body: '{}' });
  prueba('S02', 'CSRF', 'Escritura sin cabecera X-Mype-Client', r.status === 403 ? OK : FALLA, `HTTP ${r.status}`); }
// S03 origen no autorizado
{ const r = await fetch(BASE + '/api/productos', { method: 'POST', headers: { ...CLIENT, Origin: 'http://sitio-malicioso.example', Cookie: cookie }, body: '{}' });
  prueba('S03', 'CSRF', 'Escritura desde un origen no autorizado', r.status === 403 ? OK : FALLA, `HTTP ${r.status}`); }
// S04 credenciales inválidas
{ const { res } = await login('admin@mype.pe', 'incorrecta'); const t = await res.text();
  prueba('S04', 'Autenticación', 'Login con contraseña incorrecta', res.status === 401 ? OK : FALLA, `HTTP ${res.status}`);
  prueba('S04b', 'Autenticación', 'El mensaje de error no revela si el correo existe', !/no existe|inexistente/i.test(t) ? OK : OBS, t.slice(0, 80)); }
// S05 inyección SQL en login
for (const payload of ["' OR '1'='1", "admin@mype.pe' --", "'; DROP TABLE comerciante; --"]) {
  const { res } = await login(payload, payload);
  prueba('S05', 'Inyección SQL', `Login con payload ${payload}`, res.status === 401 || res.status === 400 ? OK : FALLA, `HTTP ${res.status}`);
}
// S06 cookie de sesión
{ const raw = (r0.headers.getSetCookie ? r0.headers.getSetCookie() : [r0.headers.get('set-cookie') || '']).join(' | ');
  prueba('S06', 'Sesión', 'Cookie con HttpOnly', /httponly/i.test(raw) ? OK : FALLA, raw.slice(0, 120));
  prueba('S06b', 'Sesión', 'Cookie con SameSite=Strict', /samesite=strict/i.test(raw) ? OK : FALLA, raw.slice(0, 120));
  prueba('S06c', 'Sesión', 'Cookie con Secure (requiere HTTPS)', /;\s*secure/i.test(raw) ? OK : OBS, 'En HTTP local no aplica; activar al publicar con HTTPS'); }
// S07 fijación de sesión: al iniciar sesión estando ya autenticado se emite un identificador nuevo
{ const { cookie: c1 } = await login();
  const r2 = await fetch(BASE + '/api/auth/login', { method: 'POST', headers: { ...CLIENT, Cookie: c1 }, body: JSON.stringify({ email: process.env.DEMO_EMAIL || 'admin@mype.pe', password: process.env.DEMO_PASSWORD || 'Mype2026!' }) });
  const c2 = cookiesDe(r2);
  prueba('S07', 'Sesión', 'El identificador de sesión se renueva al iniciar sesión', c2 && c1 !== c2 ? OK : FALLA, 'Antes: ' + c1.slice(0, 24) + '… · Después: ' + c2.slice(0, 24) + '…'); }
// S08 cierre de sesión invalida la cookie
{ const { cookie: c } = await login(); await llamar('/api/auth/logout', { metodo: 'POST', cookie: c }); const r = await llamar('/api/productos', { cookie: c });
  prueba('S08', 'Sesión', 'Tras cerrar sesión la cookie deja de servir', r.res.status === 401 ? OK : FALLA, `HTTP ${r.res.status}`); }
// S09 cabeceras de seguridad
{ const r = await llamar('/api/productos', { cookie });
  prueba('S09', 'Cabeceras', 'Cache-Control: no-store en la API', /no-store/i.test(r.res.headers.get('cache-control') || '') ? OK : FALLA, r.res.headers.get('cache-control') || '(ausente)');
  prueba('S09b', 'Cabeceras', 'X-Content-Type-Options: nosniff', /nosniff/i.test(r.res.headers.get('x-content-type-options') || '') ? OK : OBS, r.res.headers.get('x-content-type-options') || '(ausente)'); }
// S10 XSS almacenado: el texto se guarda y se devuelve como dato JSON, nunca como HTML
{ const xss = '<script>alert(1)</script>';
  const r = await llamar('/api/productos', { metodo: 'POST', cookie, cuerpo: { comercianteId: COMERCIANTE, nombre: xss, categoria: 'Prueba', precioBase: 1 } });
  const ct = r.res.headers.get('content-type') || '';
  prueba('S10', 'XSS', 'Texto con <script> se devuelve como dato (Content-Type JSON)', /application\/json/i.test(ct) && r.res.status < 400 ? OK : FALLA, `HTTP ${r.res.status} · ${ct}`);
  prueba('S10b', 'XSS', 'La interfaz escapa el HTML al mostrar (función esc de app.js)', OBS, 'Verificación manual: el producto "<script>…" debe verse como texto en Inventario'); }
// S11 manipulación de precio en la venta (el servidor debe calcular el total)
{ const vs = JSON.parse((await llamar('/api/productos/variantes', { cookie })).texto); const v = vs.find((x) => x.stockActual > 2);
  if (v) { const r = await llamar('/api/ventas', { metodo: 'POST', cookie, cuerpo: { comercianteId: COMERCIANTE, metodoPago: 'efectivo', total: 0.01, items: [{ varianteId: v.id, cantidad: 1, precioUnitario: 0.01 }] } });
    let total = null; try { total = JSON.parse(r.texto).venta?.total; } catch { /* ignorar */ }
    prueba('S11', 'Lógica de negocio', 'El servidor ignora el precio/total enviado por el cliente', r.res.status < 300 && Number(total) >= Number(v.precioVenta) ? OK : FALLA, `total devuelto: ${total} · precio SKU: ${v.precioVenta}`); }
  else prueba('S11', 'Lógica de negocio', 'Manipulación de precio', OBS, 'Sin SKU con stock suficiente para probar'); }
// S12 cantidades inválidas / sobreventa
{ const vs = JSON.parse((await llamar('/api/productos/variantes', { cookie })).texto); const v = vs[0];
  for (const [nombre, cantidad] of [['cantidad negativa', -5], ['cantidad cero', 0], ['sobreventa', 999999]]) {
    const r = await llamar('/api/ventas', { metodo: 'POST', cookie, cuerpo: { comercianteId: COMERCIANTE, metodoPago: 'efectivo', items: [{ varianteId: v.id, cantidad }] } });
    prueba('S12', 'Validación', `Venta con ${nombre}`, r.res.status === 400 ? OK : FALLA, `HTTP ${r.res.status}`); } }
// S13 JSON malformado no filtra trazas
{ const r = await fetch(BASE + '/api/productos', { method: 'POST', headers: { ...CLIENT, Cookie: cookie }, body: '{"nombre": ' }); const t = await r.text();
  prueba('S13', 'Manejo de errores', 'JSON malformado no expone trazas internas', r.status >= 400 && !/at (org|java|pe)\.|Exception/.test(t) ? OK : FALLA, `HTTP ${r.status} · ${t.slice(0, 80)}`); }
// S14 recursos de administración expuestos
for (const ruta of ['/h2-console', '/actuator', '/actuator/env']) {
  const r = await fetch(BASE + ruta); prueba('S14', 'Exposición', `Recurso ${ruta} no accesible`, r.status === 404 || r.status === 401 || r.status === 403 ? OK : FALLA, `HTTP ${r.status}`); }
// S15 alta de comerciantes bloqueada
{ const r = await llamar('/api/comerciantes', { metodo: 'POST', cookie, cuerpo: { nombreNegocio: 'x', telefono: '1' } });
  prueba('S15', 'Control de acceso', 'No se permite crear otra tienda (alcance de una tienda)', r.res.status === 403 ? OK : FALLA, `HTTP ${r.res.status}`); }

const conteo = (e) => resultados.filter((r) => r.estado === e).length;
const clase = { [OK]: 'ok', [FALLA]: 'no', [OBS]: 'warn' };
let cuerpo = '<h2>1. Objetivo y alcance</h2><p>Verificar controles básicos de seguridad de la API REST de MypeInventario: autenticación, sesión, CSRF, inyección SQL, XSS, validación de entradas, manejo de errores y exposición de recursos. Metodología: pruebas de caja negra manuales automatizadas con un script, alineadas con categorías de OWASP Top 10 (A01 control de acceso, A03 inyección, A05 configuración, A07 autenticación).</p>';
cuerpo += `<h2>2. Resumen</h2><table><tr><th>Pasa</th><th>Falla</th><th>Observación</th><th>Total</th></tr><tr><td class="ok">${conteo(OK)}</td><td class="no">${conteo(FALLA)}</td><td class="warn">${conteo(OBS)}</td><td>${resultados.length}</td></tr></table>`;
cuerpo += '<h2>3. Detalle de pruebas</h2><table><tr><th>ID</th><th>Categoría</th><th>Prueba</th><th>Resultado</th><th>Evidencia</th></tr>' + resultados.map((r) => `<tr><td>${r.id}</td><td>${esc(r.categoria)}</td><td>${esc(r.descripcion)}</td><td class="${clase[r.estado]}">${r.estado}</td><td><small>${esc(r.evidencia)}</small></td></tr>`).join('') + '</table>';
cuerpo += '<h2>4. Hallazgos y recomendaciones</h2><ul>' + resultados.filter((r) => r.estado !== OK).map((r) => `<li><b>${r.id} (${r.estado}):</b> ${esc(r.descripcion)}. ${esc(r.evidencia)}</li>`).join('') + (conteo(OK) === resultados.length ? '<li>No se encontraron hallazgos en las pruebas ejecutadas.</li>' : '') + '</ul><p><small>Limitaciones: no se realizó prueba de penetración con herramientas externas ni análisis de dependencias; la autorización por usuario y rol queda como trabajo futuro.</small></p>';
writeFileSync('InformePruebaSeguridad.html', paginaHtml('Informe de prueba de seguridad', 'MypeInventario · Desarrollo Web Integrado', cuerpo));
writeFileSync('resultados_seguridad.json', JSON.stringify(resultados, null, 2));
console.log(`\nPasa: ${conteo(OK)} · Falla: ${conteo(FALLA)} · Observación: ${conteo(OBS)}\nAbre InformePruebaSeguridad.html en Chrome y usa Imprimir > Guardar como PDF.`);
