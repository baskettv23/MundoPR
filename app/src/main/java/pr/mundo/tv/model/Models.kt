package pr.mundo.tv.model

/** Una lista / servidor que el usuario añade (M3U o Xtream). */
data class Source(
    val id: String,
    var name: String,
    val type: String,          // "m3u" o "xtream"
    val url: String = "",      // M3U: url cruda o get.php
    val host: String = "",     // Xtream: http://host:puerto
    val username: String = "",
    val password: String = "",
    var region: String = ""    // bandera/emoji o país opcional
)

/** Un canal, película o episodio reproducible. */
data class MediaItem(
    val name: String,
    val url: String,
    val logo: String? = null,
    val group: String? = null,
    val type: String = TYPE_LIVE,   // live / movie / series
    val id: String = ""
) {
    companion object {
        const val TYPE_LIVE = "live"
        const val TYPE_MOVIE = "movie"
        const val TYPE_SERIES = "series"
    }
}

/** Una categoría con sus items. */
data class Category(
    val name: String,
    val items: MutableList<MediaItem> = mutableListOf()
)

/** Todo el contenido cargado de una fuente, separado por tipo. */
data class Content(
    val live: MutableList<Category> = mutableListOf(),
    val movies: MutableList<Category> = mutableListOf(),
    val series: MutableList<Category> = mutableListOf()
) {
    fun isEmpty() = live.isEmpty() && movies.isEmpty() && series.isEmpty()
}
