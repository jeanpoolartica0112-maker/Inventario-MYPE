// Utilidades compartidas por las pruebas de rendimiento y seguridad.
export const BASE = process.env.BASE_URL || 'http://localhost:8080/mypeinventario';
export const EMAIL = process.env.DEMO_EMAIL || 'admin@mype.pe';
export const PASSWORD = process.env.DEMO_PASSWORD || 'Mype2026!';
export const CLIENT = { 'X-Mype-Client': 'web', 'Content-Type': 'application/json' };

/** Devuelve las cookies de respuesta como un solo encabezado Cookie. */
export function cookiesDe(res) {
  const lista = res.headers.getSetCookie ? res.headers.getSetCookie() : [res.headers.get('set-cookie')].filter(Boolean);
  return lista.map((c) => c.split(';')[0]).join('; ');
}

export async function login(email = EMAIL, password = PASSWORD) {
  const res = await fetch(BASE + '/api/auth/login', { method: 'POST', headers: CLIENT, body: JSON.stringify({ email, password }) });
  return { res, cookie: cookiesDe(res) };
}

export async function llamar(ruta, { metodo = 'GET', cuerpo, cookie, cabeceras = {} } = {}) {
  const h = { ...(metodo === 'GET' ? {} : CLIENT), ...cabeceras };
  if (cookie) h.Cookie = cookie;
  const t0 = performance.now();
  const res = await fetch(BASE + ruta, { method: metodo, headers: h, body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo) });
  const texto = await res.text();
  return { res, texto, ms: performance.now() - t0 };
}

export const esc = (s) => String(s).replace(/[&<>]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;' }[c]));

export function paginaHtml(titulo, subtitulo, cuerpo) {
  return `<!doctype html><html lang="es"><meta charset="utf-8"><title>${esc(titulo)}</title>
<style>body{font-family:"Times New Roman",serif;max-width:820px;margin:32px auto;color:#111;line-height:1.45}
h1{font-size:22px;margin:0}h2{font-size:16px;margin-top:26px;border-bottom:1px solid #999}table{border-collapse:collapse;width:100%;font-size:13px;margin:10px 0}
th,td{border:1px solid #888;padding:5px 7px;text-align:left;vertical-align:top}th{background:#e8edf5}.ok{color:#0a6b2d;font-weight:bold}.no{color:#a30d0d;font-weight:bold}.warn{color:#9a6200;font-weight:bold}
.meta{color:#444;font-size:13px}small{color:#555}</style>
<h1>${esc(titulo)}</h1><p class="meta">${esc(subtitulo)}<br>Generado: ${new Date().toLocaleString('es-PE')} · Objetivo: ${esc(BASE)}</p>${cuerpo}</html>`;
}
