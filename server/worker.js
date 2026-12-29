// Servidor público de Android Developer en Cloudflare Workers.
// URL: https://android-developer.cruzangelsaid34.workers.dev
// Lee los JSON de este repo en cada petición: editas server/*.json en GitHub
// y la app lo ve en su siguiente actualización automática (cada 60 s).
// POST /api/foto {foto:"<base64>", pregunta:"..."} -> diagnóstico paso a paso
// con Workers AI (binding AI). Sin llaves en el código.
const B = 'https://raw.githubusercontent.com/cruzangelsaid34/Android-Developer/main/server/';
async function leer(n) { try { const r = await fetch(B + n + '?t=' + Date.now(), { cf: { cacheTtl: 0 } }); return await r.json(); } catch (e) { return []; } }
export default {
  async fetch(req, env) {
    const p = new URL(req.url).pathname;
    const h = { 'Content-Type': 'application/json; charset=utf-8', 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Methods': 'GET,POST,OPTIONS', 'Access-Control-Allow-Headers': 'Content-Type', 'Cache-Control': 'no-store' };
    const j = (v, s = 200) => new Response(JSON.stringify(v), { status: s, headers: h });
    if (req.method === 'OPTIONS') return new Response(null, { headers: h });
    if (p === '/api/foto') {
      if (req.method !== 'POST') return j({ error: 'Manda la foto con POST: {"foto":"base64","pregunta":"..."}' }, 405);
      if (!env || !env.AI) return j({ error: 'Falta activar la IA (Workers AI) en el servidor. Avísale a Jolly para activarla.' }, 503);
      let datos; try { datos = await req.json(); } catch (e) { return j({ error: 'No se pudo leer la foto. Inténtalo otra vez.' }, 400); }
      const b64 = String(datos.foto || '').replace(/^data:image\/\w+;base64,/, '');
      if (!b64 || b64.length < 100) return j({ error: 'No llegó ninguna foto. Toma o elige una foto primero.' }, 400);
      if (b64.length > 4000000) return j({ error: 'La foto está muy pesada. Toma otra más ligera.' }, 413);
      const pregunta = String(datos.pregunta || '').slice(0, 300);
      const prompt = 'Eres técnico experto en Android. Mira la foto (puede ser un ajuste de Android, una pantalla, un error o una falla física de un celular). Responde en español sencillo, en este orden: 1) Qué se ve en la foto. 2) Cuál es el problema probable. 3) Cómo repararlo paso a paso, con pasos numerados claros. 4) Advertencias de seguridad si aplica (apagar el equipo, garantía, batería). Si la foto no es de Android ni de un celular, dilo y pide una foto del ajuste o la falla.' + (pregunta ? ' Lo que quiere arreglar la persona: ' + pregunta : '');
      try {
        const bin = atob(b64); const bytes = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
        let r;
        try { r = await env.AI.run('@cf/meta/llama-3.2-11b-vision-instruct', { image: [...bytes], prompt, max_tokens: 700 }); }
        catch (e1) { try { await env.AI.run('@cf/meta/llama-3.2-11b-vision-instruct', { prompt: 'agree' }); } catch (e2) {} r = await env.AI.run('@cf/meta/llama-3.2-11b-vision-instruct', { image: [...bytes], prompt, max_tokens: 700 }); }
        const texto = (r && (r.description || r.response || r.text)) || '';
        if (!texto) return j({ error: 'La IA no pudo analizar la foto. Inténtalo con otra foto más clara.' }, 502);
        return j({ respuesta: texto });
      } catch (e) {
        return j({ error: 'La IA no respondió: ' + String(e && e.message || e).slice(0, 200) }, 502);
      }
    }
    if (p === '/') return j({ app: 'Android Developer', rutas: ['/api/noticias', '/api/trucos', '/api/modelos', '/api/reparar', '/api/historia', '/api/usar', '/api/paginas', '/api/todo', 'POST /api/foto'] });
    const rutas = { '/api/modelos': 'modelos.json', '/api/reparar': 'reparar.json', '/api/historia': 'historia.json', '/api/usar': 'comoseusa.json', '/api/paginas': 'paginas.json' };
    if (rutas[p]) return j(await leer(rutas[p]));
    if (p === '/api/noticias' || p === '/api/trucos' || p === '/api/todo') {
      const n = await leer('noticias.json');
      if (p === '/api/noticias') return j(n.noticias || n);
      if (p === '/api/trucos') return j(n.trucos || []);
      const [modelos, reparar, historia, usar, paginas] = await Promise.all([leer('modelos.json'), leer('reparar.json'), leer('historia.json'), leer('comoseusa.json'), leer('paginas.json')]);
      return j({ noticias: n.noticias || [], trucos: n.trucos || [], modelos, reparar, historia, usar, paginas });
    }
    return j({ error: 'No encontrado' }, 404);
  }
};
