# Android Developer

App Android de código abierto creada para Angel: todo sobre Android en un solo lugar, con **Noticias**, **Trucos** y **Todo Android**, búsqueda y contenido guardado para usarla sin conexión.

Inspirada en la idea de Now in Android, pero ligera y en español.

## Servidor de noticias

No necesita instalar nada, solo Node:

```bash
cd server
node server.js
```

Queda en `http://localhost:3000` con rutas `/api/noticias`, `/api/trucos` y `/api/todo`.
Para publicar noticias nuevas edita `server/noticias.json` y reinicia el servidor.

## Conectar la app al servidor

En la app, arriba, pega la URL y toca **Cargar noticias del servidor**. Ejemplos:

- Emulador Android: `http://10.0.2.2:3000/api/noticias`
- Celular en la misma Wi-Fi: `http://IP-DE-TU-COMPU:3000/api/noticias`
- Servidor en internet: `https://tu-servidor.com/api/noticias`

Si no hay servidor, la app muestra su contenido local y sigue funcionando.

## Compilar el APK

Con Android Studio: abre esta carpeta y pulsa Run, o Build > Build APK(s).

Sin Android Studio, en GitHub ve a **Actions > Compilar APK** y descarga el artefacto `AndroidDeveloper-APK`.

## Estructura

- `app/` — app Android en Kotlin, sin dependencias pesadas.
- `server/` — servidor mínimo en Node, sin dependencias.
