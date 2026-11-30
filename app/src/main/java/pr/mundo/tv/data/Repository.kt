package pr.mundo.tv.data

import okhttp3.OkHttpClient
import okhttp3.Request
import pr.mundo.tv.model.Category
import pr.mundo.tv.model.Content
import pr.mundo.tv.model.MediaItem
import pr.mundo.tv.model.Source
import java.util.concurrent.TimeUnit

/** Carga el contenido de una fuente y lo guarda en memoria mientras la app vive. */
object Repository {

    private val cache = HashMap<String, Content>()
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun cached(sourceId: String): Content? = cache[sourceId]

    /** Debe llamarse en un hilo de fondo. */
    fun load(source: Source, force: Boolean = false): Content {
        if (!force) cache[source.id]?.let { return it }
        val content = when {
            source.type == "xtream" ->
                XtreamClient.loadContent(
                    XtreamClient.credsFrom(source.host, source.username, source.password)
                )
            else -> {
                // Puede ser un get.php (Xtream disfrazado) o un M3U plano.
                val creds = XtreamClient.credsFromUrl(source.url)
                if (creds != null) XtreamClient.loadContent(creds)
                else parseM3u(source.url)
            }
        }
        cache[source.id] = content
        return content
    }

    fun episodes(source: Source, seriesId: String): List<MediaItem> {
        val creds = if (source.type == "xtream")
            XtreamClient.credsFrom(source.host, source.username, source.password)
        else XtreamClient.credsFromUrl(source.url)
        return if (creds != null) XtreamClient.loadEpisodes(creds, seriesId) else emptyList()
    }

    private fun parseM3u(url: String): Content {
        val content = Content()
        val text = try {
            val req = Request.Builder().url(url).header("User-Agent", "MundoPR/1.0").build()
            http.newCall(req).execute().use { it.body?.string() ?: "" }
        } catch (e: Exception) { "" }
        if (text.isBlank()) return content
        val items = M3UParser.parse(text)
        fun group(list: List<MediaItem>): MutableList<Category> {
            val byCat = LinkedHashMap<String, Category>()
            for (i in list) {
                val cat = i.group ?: "Otros"
                byCat.getOrPut(cat) { Category(cat) }.items.add(i)
            }
            return ArrayList(byCat.values)
        }
        content.live.addAll(group(items.filter { it.type == MediaItem.TYPE_LIVE }))
        content.movies.addAll(group(items.filter { it.type == MediaItem.TYPE_MOVIE }))
        content.series.addAll(group(items.filter { it.type == MediaItem.TYPE_SERIES }))
        return content
    }

    fun clearCache() = cache.clear()
}
