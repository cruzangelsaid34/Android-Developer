# Android Developer

App Android de código abierto creada para Angel: todo sobre Android en un solo lugar, con **Noticias**, **Trucos**, **Modelos** (cientos de modelos por marca, con buscador), **Reparar** (guías paso a paso por falla: herramientas, pasos y cómo probar), **Historia** (Android 1.0 de 2008 a la actualidad) y **Cómo se usa** (guías de uso paso a paso) y **Páginas** (enlaces oficiales que abren en el navegador, con buscador de developer.android.com) y **Todo Android**. Pantalla de carga con logo animado y contenido guardado para usarla sin conexión.

## Actualización automática en tiempo real

La app consulta el servidor al abrir y **cada 60 segundos** mientras está abierta, sin que toques nada, y muestra "🔴 En vivo · Actualizado HH:mm:ss". Si no hay servidor, usa su contenido local y reintenta sola.

## Servidor

Solo Node, sin instalar nada:

```bash
cd server
node server.js
```

Rutas: `/api/noticias`, `/api/trucos`, `/api/modelos`, `/api/reparar`, `/api/historia`, `/api/usar`, `/api/paginas`, `/api/todo`.

El servidor lee los JSON en cada petición: **edita el archivo y la app lo ve en su siguiente actualización, sin reiniciar el servidor ni reinstalar la app.**

- Noticias/trucos: edita `server/noticias.json`
- Modelos: agrega entradas en `server/modelos.json` (así la lista crece sin tocar la app)
- Reparaciones: edita `server/reparar.json`
- Historia/versiones: edita `server/historia.json`
- Cómo se usa: edita `server/comoseusa.json`
- Páginas/enlaces: edita `server/paginas.json` (campo `enlace`)
- Fotos: cada entrada puede llevar `"foto":"https://..."` y la app la muestra en la tarjeta

Formato de cada entrada: `{"seccion":"Modelos","titulo":"Samsung Galaxy S24","texto":"...","etiqueta":"Samsung"}`

## Conectar la app al servidor

En la app pega la URL base o la de noticias. Ejemplos:

- Emulador: `http://10.0.2.2:3000/api/noticias`
- Celular en la misma Wi-Fi: `http://IP-DE-TU-COMPU:3000/api/noticias`
- Internet: `https://tu-servidor.com/api/noticias`

Para que actualice en tiempo real desde cualquier lugar, el servidor debe estar publicado en internet (por ejemplo Cloudflare, Railway o Render) y esa URL va en la app.

## Compilar el APK

En GitHub: **Actions > Compilar APK**, descarga el artefacto `AndroidDeveloper-APK`. Se compila solo en cada push a `main`.

## Estructura

- `app/` — app Android en Kotlin, sin dependencias pesadas.
- `server/` — servidor Node sin dependencias + JSON de contenido.

## Servidor público (tiempo real)

El servidor ya está publicado en Cloudflare Workers:

**https://android-developer.cruzangelsaid34.workers.dev**

Rutas: `/api/noticias`, `/api/trucos`, `/api/modelos`, `/api/reparar`, `/api/historia`, `/api/usar`, `/api/paginas`, `/api/todo`.

La app ya trae esa URL por defecto y se actualiza sola cada 60 segundos desde cualquier lugar. El Worker lee los JSON de este repo (`server/*.json`) en cada petición: editas un JSON aquí en GitHub y la app lo ve en su siguiente actualización, sin reinstalar. El código del Worker está en `server/worker.js`.

## Diagnóstico por foto y notificaciones
- Sección **Foto**: toma o elige una foto de un ajuste o una falla, toca **Analizar foto** y la IA del servidor (Workers AI, `POST /api/foto`) responde paso a paso cómo repararlo.
- **Notificaciones**: al abrir pide permiso; revisa el servidor cada 15 minutos en segundo plano y avisa con sonido si hay contenido nuevo.
- Sección **Chat**: chat con IA sobre todo lo que trae Android, el sistema (ajustes, funciones, versiones, cómo se usa y fallas de software), no sobre marcas de teléfono. Usa Workers AI en el servidor (`POST /api/chat`), sin llaves en la app.
