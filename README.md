# Mundo PR

App de Android para listas IPTV (M3U y Xtream Codes), con diseño oscuro y acento turquesa.
Trabaja **solo con listas**: no trae ningún contenido incluido. Tú añades tus listas desde
la propia app y se **quedan guardadas en el teléfono**.

## Qué hace
- Servidores/listas tipo "Server 1, Server 2…" (M3U o Xtream).
- Botón **+ M3U** para añadir listas; se guardan aunque cierres la app.
- **Inicio**, **En directo**, **Catálogo**, **Favoritos** y **Más**.
- Separación automática por categorías (TV en vivo, películas, series).
- Buscador, favoritos (mantén pulsada una tarjeta) y reproductor **ExoPlayer**.
- Ajustes: idioma, reproductor, control parental con PIN, borrar listas.
- Compatible con teléfono y Android TV / Google TV (control remoto).

## Cómo sacar el APK (sin instalar nada en la PC)
1. Crea el repo **MundoPR** en tu GitHub (`baskettv23`) y sube estos archivos
   (o descomprime el zip dentro del repo).
2. En GitHub, pestaña **Actions** → activa los workflows si lo pide.
3. Cada vez que subas cambios a `main`, se compila solo.
   También puedes ir a **Actions → Build APK → Run workflow**.
4. Cuando termine, abre el workflow y descarga el artefacto **MundoPR-apk**
   (`app-debug.apk`). Ese es tu instalador.

## Instalar
- En el teléfono/TV, activa "Instalar apps de orígenes desconocidos" y abre el `app-debug.apk`.

## Añadir una lista dentro de la app
- Toca **+ M3U**.
- Pon un nombre (ej. *Server 1*, *España*, *Latino*).
- Pega la **URL** (M3U o `get.php...`), o llena **Servidor / Usuario / Contraseña** si es Xtream.
- **Guardar**. La lista queda guardada y seleccionada.

## Notas
- Las listas las pones tú; la app no incluye ninguna.
- Si una lista no carga, revisa la URL o que la cuenta esté activa.
- El contador de "usuarios conectados" de otras apps necesita un servidor propio;
  aquí no se incluye.
