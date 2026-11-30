// Prueba de rendimiento (carga) de MypeInventario. Uso: node rendimiento.mjs
// Mide latencia y throughput de operaciones de lectura críticas con usuarios concurrentes
// y contrasta el resultado con el RNF03 (respuesta menor a 2 segundos).
import { writeFileSync } from 'node:fs';
import { login, llamar, paginaHtml, esc } from './comun.mjs';

const ESCENARIOS = [{ usuarios: 5, solicitudes: 100 }, { usuarios: 20, solicitudes: 400 }, { usuarios: 50, solicitudes: 1000 }];
const OPERACIONES = [
  { nombre: 'Consulta de stock (GET /api/productos/variantes)', ruta: '/api/productos/variantes' },
  { nombre: 'Resumen del negocio (GET /api/dashboard)', ruta: '/api/dashboard' },
  { nombre: 'Historial de ventas (GET /api/ventas)', ruta: '/api/ventas' },
  { nombre: 'Historial de movimientos (GET /api/movimientos)', ruta: '/api/movimientos' },
];
const UMBRAL_MS = 2000;
const percentil = (v, p) => v[Math.min(v.length - 1, Math.floor((p / 100) * v.length))];

async function ejecutar(op, esc_, cookie) {
  const tiempos = []; let errores = 0; let siguiente = 0;
  const t0 = performance.now();
  await Promise.all(Array.from({ length: esc_.usuarios }, async () => {
    while (siguiente < esc_.solicitudes) {
      siguiente += 1;
      try { const r = await llamar(op.ruta, { cookie }); if (r.res.status !== 200) errores += 1; tiempos.push(r.ms); }
      catch { errores += 1; }
    }
  }));
  const seg = (performance.now() - t0) / 1000;
  tiempos.sort((a, b) => a - b);
  const media = tiempos.reduce((a, b) => a + b, 0) / (tiempos.length || 1);
  return { n: tiempos.length + errores, errores, media, p50: percentil(tiempos, 50) || 0, p95: percentil(tiempos, 95) || 0, p99: percentil(tiempos, 99) || 0, max: tiempos[tiempos.length - 1] || 0, rps: (tiempos.length / seg) };
}

const { res, cookie } = await login();
if (res.status !== 200) { console.error('No se pudo iniciar sesión (' + res.status + '). ¿Está el servidor encendido?'); process.exit(1); }
const filas = []; let cuerpo = '';
for (const op of OPERACIONES) {
  for (const e of ESCENARIOS) {
    const r = await ejecutar(op, e, cookie);
    const cumple = r.p95 < UMBRAL_MS && r.errores === 0;
    filas.push({ op: op.nombre, ...e, ...r, cumple });
    console.log(`${op.nombre} | ${e.usuarios} usuarios | p95=${r.p95.toFixed(0)} ms | errores=${r.errores} | ${r.rps.toFixed(0)} req/s`);
  }
}
const f = (x) => x.toFixed(1);
cuerpo += '<h2>1. Objetivo y alcance</h2><p>Comprobar el requerimiento no funcional RNF03: las operaciones críticas de consulta deben responder en menos de 2 segundos en condiciones normales. La prueba se ejecutó sobre el backend desplegado en Tomcat con la base H2 de demostración, usando solicitudes HTTP autenticadas con la sesión del administrador.</p>';
cuerpo += `<h2>2. Escenarios</h2><p>Se ejecutaron ${OPERACIONES.length} operaciones de lectura con ${ESCENARIOS.map((e) => e.usuarios).join(', ')} usuarios concurrentes. Criterio de aceptación: percentil 95 menor a ${UMBRAL_MS} ms y 0 errores.</p>`;
cuerpo += '<h2>3. Resultados</h2><table><tr><th>Operación</th><th>Usuarios</th><th>Solicitudes</th><th>Media (ms)</th><th>p50</th><th>p95</th><th>p99</th><th>Máx.</th><th>Req/s</th><th>Errores</th><th>Resultado</th></tr>' +
  filas.map((r) => `<tr><td>${esc(r.op)}</td><td>${r.usuarios}</td><td>${r.n}</td><td>${f(r.media)}</td><td>${f(r.p50)}</td><td>${f(r.p95)}</td><td>${f(r.p99)}</td><td>${f(r.max)}</td><td>${r.rps.toFixed(0)}</td><td>${r.errores}</td><td class="${r.cumple ? 'ok' : 'no'}">${r.cumple ? 'Cumple' : 'No cumple'}</td></tr>`).join('') + '</table>';
const todas = filas.every((r) => r.cumple);
cuerpo += `<h2>4. Conclusión</h2><p class="${todas ? 'ok' : 'warn'}">${todas ? 'Todas las operaciones cumplen el RNF03 en los escenarios probados.' : 'Algunas operaciones superaron el umbral; revisar los escenarios marcados como "No cumple".'}</p><p><small>Alcance: prueba académica en un solo equipo y con datos de demostración; no sustituye una prueba de capacidad en un entorno productivo ni acredita disponibilidad del 99 %.</small></p>`;
writeFileSync('InformePruebaRendimiento.html', paginaHtml('Informe de prueba de rendimiento', 'MypeInventario · Desarrollo Web Integrado', cuerpo));
writeFileSync('resultados_rendimiento.json', JSON.stringify(filas, null, 2));
console.log('\nListo: abre InformePruebaRendimiento.html en Chrome y usa Imprimir > Guardar como PDF.');
