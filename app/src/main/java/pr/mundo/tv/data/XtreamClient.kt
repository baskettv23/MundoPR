package pr.mundo.tv.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.OkHttpClient
import okhttp3.Request
import pr.mundo.tv.model.Category
import pr.mundo.tv.model.Content
import pr.mundo.tv.model.MediaItem
import java.net.URLDecoder
import java.util.concurrent.TimeUnit

/** Cliente de la API Xtream Codes (player_api.php). */
object XtreamClient {

    private val gson = Gson()
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    data class Creds(val host: String, val user: String, val pass: String)

    /** Detecta si una URL es de tipo Xtream (get.php con usuario y clave). */
    fun credsFromUrl(url: String): Creds? {
        return try {
            val u = java.net.URI(url)
            if (!url.contains("username=") || !url.contains("password=")) return null
            val host = "${u.scheme}://${u.host}" + if (u.port > 0) ":${u.port}" else ""
            val q = u.rawQuery ?: return null
            val params = q.split("&").mapNotNull {
                val p = it.split("=", limit = 2)
                if (p.size == 2) p[0] to URLDecoder.decode(p[1], "UTF-8") else null
            }.toMap()
            val user = params["username"] ?: return null
            val pass = params["password"] ?: return null
            Creds(host, user, pass)
        } catch (e: Exception) { null }
    }

    fun credsFrom(host: String, user: String, pass: String) =
        Creds(host.trimEnd('/'), user, pass)

    private fun api(c: Creds, action: String, extra: String = ""): String =
        "${c.host}/player_api.php?username=${c.user}&password=${c.pass}&action=$action$extra"

    private fun getJson(url: String): List<Map<String, Any?>> {
        val req = Request.Builder().url(url)
            .header("User-Agent", "MundoPR/1.0").build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string() ?: return emptyList()
            val type = object : TypeToken<List<Map<String, Any?>>>() {}.type
            return try { gson.fromJson(body, type) ?: emptyList() }
            catch (e: Exception) { emptyList() }
        }
    }

    private fun str(m: Map<String, Any?>, vararg keys: String): String {
        for (k in keys) m[k]?.let { return it.toString() }
        return ""
    }

    /** Carga todo el contenido (vivo, películas, series) de la fuente. */
    fun loadContent(c: Creds): Content {
        val content = Content()
        // --- TV en vivo ---
        try {
            val cats = getJson(api(c, "get_live_categories"))
                .associate { str(it, "category_id") to str(it, "category_name") }
            val streams = getJson(api(c, "get_live_streams"))
            val byCat = HashMap<String, Category>()
            for (s in streams) {
                val catId = str(s, "category_id")
                val catName = cats[catId] ?: "Otros"
                val id = str(s, "stream_id")
                val ext = "m3u8"
                val item = MediaItem(
                    name = str(s, "name"),
                    url = "${c.host}/live/${c.user}/${c.pass}/$id.$ext",
                    logo = str(s, "stream_icon").ifBlank { null },
                    group = catName,
                    type = MediaItem.TYPE_LIVE,
                    id = id
                )
                byCat.getOrPut(catName) { Category(catName) }.items.add(item)
            }
            content.live.addAll(byCat.values)
        } catch (e: Exception) { }
        // --- Películas (VOD) ---
        try {
            val cats = getJson(api(c, "get_vod_categories"))
                .associate { str(it, "category_id") to str(it, "category_name") }
            val streams = getJson(api(c, "get_vod_streams"))
            val byCat = HashMap<String, Category>()
            for (s in streams) {
                val catId = str(s, "category_id")
                val catName = cats[catId] ?: "Películas"
                val id = str(s, "stream_id")
                val ext = str(s, "container_extension").ifBlank { "mp4" }
                val item = MediaItem(
                    name = str(s, "name"),
                    url = "${c.host}/movie/${c.user}/${c.pass}/$id.$ext",
                    logo = str(s, "stream_icon", "cover").ifBlank { null },
                    group = catName,
                    type = MediaItem.TYPE_MOVIE,
                    id = id
                )
                byCat.getOrPut(catName) { Category(catName) }.items.add(item)
            }
            content.movies.addAll(byCat.values)
        } catch (e: Exception) { }
        // --- Series (solo el listado; los episodios se cargan al abrir) ---
        try {
            val cats = getJson(api(c, "get_series_categories"))
                .associate { str(it, "category_id") to str(it, "category_name") }
            val list = getJson(api(c, "get_series"))
            val byCat = HashMap<String, Category>()
            for (s in list) {
                val catId = str(s, "category_id")
                val catName = cats[catId] ?: "Series"
                val id = str(s, "series_id")
                val item = MediaItem(
                    name = str(s, "name"),
                    url = "series://$id",   // marcador: se resuelve con loadEpisodes
                    logo = str(s, "cover").ifBlank { null },
                    group = catName,
                    type = MediaItem.TYPE_SERIES,
                    id = id
                )
                byCat.getOrPut(catName) { Category(catName) }.items.add(item)
            }
            content.series.addAll(byCat.values)
        } catch (e: Exception) { }
        return content
    }

    /** Carga los episodios de una serie bajo demanda. */
    fun loadEpisodes(c: Creds, seriesId: String): List<MediaItem> {
        val out = ArrayList<MediaItem>()
        try {
            val url = api(c, "get_series_info", "&series_id=$seriesId")
            val req = Request.Builder().url(url).header("User-Agent", "MundoPR/1.0").build()
            http.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: return out
                val map = gson.fromJson(body, Map::class.java) as? Map<*, *> ?: return out
                val episodes = map["episodes"] as? Map<*, *> ?: return out
                for ((season, eps) in episodes) {
                    val arr = eps as? List<*> ?: continue
                    for (e in arr) {
                        val ep = e as? Map<*, *> ?: continue
                        val id = ep["id"]?.toString() ?: continue
                        val ext = (ep["container_extension"]?.toString() ?: "mp4")
                        val title = ep["title"]?.toString() ?: "Episodio"
                        out.add(
                            MediaItem(
                                name = "T$season · $title",
                                url = "${c.host}/series/${c.user}/${c.pass}/$id.$ext",
                                type = MediaItem.TYPE_SERIES,
                                id = id
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) { }
        return out
    }
}
