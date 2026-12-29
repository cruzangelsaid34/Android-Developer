// Servidor público de Android Developer en Cloudflare Workers.
// URL: https://android-developer.cruzangelsaid34.workers.dev
// Lee los JSON de este repo en cada petición: editas server/*.json en GitHub
// y la app lo ve en su siguiente actualización automática (cada 60 s).
const B = 'https://raw.githubusercontent.com/cruzangelsaid34/Android-Developer/main/server/';
async function leer(n) { try { const r = await fetch(B + n + '?t=' + Date.now(), { cf: { cacheTtl: 0 } }); return await r.json(); } catch (e) { return []; } }
export default {
  async fetch(req) {
    const p = new URL(req.url).pathname;
    const h = { 'Content-Type': 'application/json; charset=utf-8', 'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-store' };
    const j = v => new Response(JSON.stringify(v), { headers: h });
    if (p === '/') return j({ app: 'Android Developer', rutas: ['/api/noticias', '/api/trucos', '/api/modelos', '/api/reparar', '/api/historia', '/api/usar', '/api/paginas', '/api/todo'] });
    const rutas = { '/api/modelos': 'modelos.json', '/api/reparar': 'reparar.json', '/api/historia': 'historia.json', '/api/usar': 'comoseusa.json', '/api/paginas': 'paginas.json' };
    if (rutas[p]) return j(await leer(rutas[p]));
    if (p === '/api/noticias' || p === '/api/trucos' || p === '/api/todo') {
      const n = await leer('noticias.json');
      if (p === '/api/noticias') return j(n.noticias || n);
      if (p === '/api/trucos') return j(n.trucos || []);
      const [modelos, reparar, historia, usar, paginas] = await Promise.all([leer('modelos.json'), leer('reparar.json'), leer('historia.json'), leer('comoseusa.json'), leer('paginas.json')]);
      return j({ noticias: n.noticias || [], trucos: n.trucos || [], modelos, reparar, historia, usar, paginas });
    }
    return new Response(JSON.stringify({ error: 'No encontrado' }), { status: 404, headers: h });
  }
};
