package pr.mundo.tv.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import pr.mundo.tv.model.MediaItem
import pr.mundo.tv.model.Source
import java.util.UUID

/**
 * Guarda las listas, los favoritos y la fuente seleccionada en el teléfono.
 * Las listas que el usuario añade se quedan guardadas aunque cierre la app.
 */
object Store {
    private const val PREF = "mundopr"
    private const val K_SOURCES = "sources"
    private const val K_SELECTED = "selected"
    private const val K_FAV = "favorites"
    private const val K_PIN = "parental_pin"
    private const val K_ADULT_HIDDEN = "adult_hidden"
    private val gson = Gson()

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    // ---- Fuentes / listas ----
    fun getSources(ctx: Context): MutableList<Source> {
        val json = prefs(ctx).getString(K_SOURCES, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Source>>() {}.type
        return try { gson.fromJson(json, type) ?: mutableListOf() }
        catch (e: Exception) { mutableListOf() }
    }

    fun saveSources(ctx: Context, list: List<Source>) {
        prefs(ctx).edit().putString(K_SOURCES, gson.toJson(list)).apply()
    }

    fun addSource(ctx: Context, s: Source) {
        val list = getSources(ctx)
        list.add(s)
        saveSources(ctx, list)
        if (getSelectedId(ctx) == null) setSelected(ctx, s.id)
    }

    fun removeSource(ctx: Context, id: String) {
        val list = getSources(ctx).filter { it.id != id }
        saveSources(ctx, list)
        if (getSelectedId(ctx) == id) {
            setSelected(ctx, list.firstOrNull()?.id)
        }
    }

    fun newId(): String = UUID.randomUUID().toString()

    // ---- Fuente seleccionada ----
    fun getSelectedId(ctx: Context): String? =
        prefs(ctx).getString(K_SELECTED, null)

    fun setSelected(ctx: Context, id: String?) {
        prefs(ctx).edit().putString(K_SELECTED, id).apply()
    }

    fun getSelected(ctx: Context): Source? {
        val id = getSelectedId(ctx) ?: return getSources(ctx).firstOrNull()
        return getSources(ctx).firstOrNull { it.id == id } ?: getSources(ctx).firstOrNull()
    }

    // ---- Favoritos ----
    fun getFavorites(ctx: Context): MutableList<MediaItem> {
        val json = prefs(ctx).getString(K_FAV, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<MediaItem>>() {}.type
        return try { gson.fromJson(json, type) ?: mutableListOf() }
        catch (e: Exception) { mutableListOf() }
    }

    fun isFavorite(ctx: Context, item: MediaItem): Boolean =
        getFavorites(ctx).any { it.url == item.url }

    fun toggleFavorite(ctx: Context, item: MediaItem): Boolean {
        val list = getFavorites(ctx)
        val existing = list.firstOrNull { it.url == item.url }
        val nowFav: Boolean
        if (existing != null) { list.remove(existing); nowFav = false }
        else { list.add(item); nowFav = true }
        prefs(ctx).edit().putString(K_FAV, gson.toJson(list)).apply()
        return nowFav
    }

    // ---- Control parental ----
    fun getPin(ctx: Context): String? = prefs(ctx).getString(K_PIN, null)
    fun setPin(ctx: Context, pin: String?) {
        prefs(ctx).edit().putString(K_PIN, pin).apply()
    }
    fun isAdultHidden(ctx: Context): Boolean =
        prefs(ctx).getBoolean(K_ADULT_HIDDEN, true)
    fun setAdultHidden(ctx: Context, hidden: Boolean) {
        prefs(ctx).edit().putBoolean(K_ADULT_HIDDEN, hidden).apply()
    }

    fun clearAll(ctx: Context) {
        prefs(ctx).edit()
            .remove(K_SOURCES).remove(K_SELECTED).remove(K_FAV)
            .apply()
    }
}
