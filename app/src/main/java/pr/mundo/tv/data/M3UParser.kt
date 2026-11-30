package pr.mundo.tv.data

import pr.mundo.tv.model.MediaItem

/** Convierte el texto de una lista M3U en items clasificados por tipo. */
object M3UParser {

    private val attr = Regex("([A-Za-z0-9_-]+)=\"([^\"]*)\"")

    fun parse(text: String): List<MediaItem> {
        val out = ArrayList<MediaItem>()
        val lines = text.split('\n')
        var name = ""
        var logo: String? = null
        var group: String? = null
        for (raw in lines) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#EXTINF", true)) {
                logo = null; group = null
                val attrs = attr.findAll(line).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                logo = attrs["tvg-logo"]?.ifBlank { null }
                group = attrs["group-title"]?.ifBlank { null }
                val comma = line.lastIndexOf(',')
                name = if (comma >= 0) line.substring(comma + 1).trim() else (attrs["tvg-name"] ?: "")
                if (name.isBlank()) name = attrs["tvg-name"] ?: "Canal"
            } else if (!line.startsWith("#")) {
                if (name.isNotBlank() || group != null) {
                    out.add(
                        MediaItem(
                            name = name.ifBlank { "Canal" },
                            url = line,
                            logo = logo,
                            group = group,
                            type = classify(group)
                        )
                    )
                }
                name = ""; logo = null; group = null
            }
        }
        return out
    }

    private fun classify(group: String?): String {
        val g = (group ?: "").lowercase()
        return when {
            g.contains("serie") || g.contains("series") || g.contains("temporada") -> MediaItem.TYPE_SERIES
            g.contains("pelicula") || g.contains("película") || g.contains("movie") ||
                g.contains("vod") || g.contains("cine") -> MediaItem.TYPE_MOVIE
            else -> MediaItem.TYPE_LIVE
        }
    }
}
