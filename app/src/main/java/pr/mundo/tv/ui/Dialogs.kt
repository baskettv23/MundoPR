package pr.mundo.tv.ui

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pr.mundo.tv.MainActivity
import pr.mundo.tv.R
import pr.mundo.tv.data.Repository
import pr.mundo.tv.data.Store
import pr.mundo.tv.data.XtreamClient
import pr.mundo.tv.model.MediaItem
import pr.mundo.tv.model.Source
import pr.mundo.tv.player.PlayerActivity

object Dialogs {

    /** Panel de servidores / listas. Tocar selecciona; papelera borra. */
    fun showLists(act: MainActivity, onChanged: () -> Unit) {
        val dlg = BottomSheetDialog(act)
        val v = LayoutInflater.from(act).inflate(R.layout.dialog_lists, null)
        dlg.setContentView(v)

        val recycler = v.findViewById<RecyclerView>(R.id.listRecycler)
        val empty = v.findViewById<TextView>(R.id.dlgEmpty)
        val count = v.findViewById<TextView>(R.id.dlgCount)
        recycler.layoutManager = LinearLayoutManager(act)

        fun refresh() {
            val sources = Store.getSources(act)
            count.text = "${sources.size} listas · ${sources.size} activas"
            if (sources.isEmpty()) {
                empty.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                empty.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                recycler.adapter = ServerAdapter(
                    sources, Store.getSelectedId(act),
                    onSelect = { s ->
                        Store.setSelected(act, s.id)
                        onChanged()
                        dlg.dismiss()
                    },
                    onDelete = { s ->
                        Store.removeSource(act, s.id)
                        onChanged()
                        refresh()
                    }
                )
            }
        }
        refresh()

        v.findViewById<TextView>(R.id.dlgClose).setOnClickListener { dlg.dismiss() }
        v.findViewById<TextView>(R.id.dlgAdd).setOnClickListener {
            dlg.dismiss()
            showAddList(act) { onChanged() }
        }
        dlg.show()
    }

    /** Añadir una lista nueva (M3U/get.php o Xtream). Se guarda en el teléfono. */
    fun showAddList(act: MainActivity, onChanged: () -> Unit) {
        val dlg = BottomSheetDialog(act)
        val v = LayoutInflater.from(act).inflate(R.layout.dialog_add_list, null)
        dlg.setContentView(v)

        val inName = v.findViewById<EditText>(R.id.inName)
        val inUrl = v.findViewById<EditText>(R.id.inUrl)
        val inHost = v.findViewById<EditText>(R.id.inHost)
        val inUser = v.findViewById<EditText>(R.id.inUser)
        val inPass = v.findViewById<EditText>(R.id.inPass)

        v.findViewById<TextView>(R.id.btnCancel).setOnClickListener { dlg.dismiss() }
        v.findViewById<TextView>(R.id.btnSave).setOnClickListener {
            val name = inName.text.toString().trim()
            val url = inUrl.text.toString().trim()
            val host = inHost.text.toString().trim()
            val user = inUser.text.toString().trim()
            val pass = inPass.text.toString().trim()

            val source: Source? = when {
                host.isNotBlank() && user.isNotBlank() && pass.isNotBlank() ->
                    Source(Store.newId(), name.ifBlank { "Server" }, "xtream",
                        host = host, username = user, password = pass)
                url.isNotBlank() -> {
                    val creds = XtreamClient.credsFromUrl(url)
                    if (creds != null)
                        Source(Store.newId(), name.ifBlank { "Server" }, "xtream",
                            host = creds.host, username = creds.user, password = creds.pass)
                    else
                        Source(Store.newId(), name.ifBlank { "Server" }, "m3u", url = url)
                }
                else -> null
            }
            if (source == null) {
                Toast.makeText(act, "Pon una URL o los datos Xtream", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Store.addSource(act, source)
            Store.setSelected(act, source.id)
            onChanged()
            dlg.dismiss()
            Toast.makeText(act, "Lista añadida", Toast.LENGTH_SHORT).show()
        }
        dlg.show()
    }

    /** Ajustes. */
    fun showSettings(act: MainActivity, onChanged: () -> Unit) {
        val dlg = BottomSheetDialog(act)
        val v = LayoutInflater.from(act).inflate(R.layout.dialog_settings, null)
        dlg.setContentView(v)

        val parentalValue = v.findViewById<TextView>(R.id.parentalValue)
        parentalValue.text = if (Store.getPin(act) != null) "PIN activado" else act.getString(R.string.set_parental_sub)

        v.findViewById<LinearLayout>(R.id.setLanguage).setOnClickListener {
            Toast.makeText(act, "Español", Toast.LENGTH_SHORT).show()
        }
        v.findViewById<LinearLayout>(R.id.setPlayer).setOnClickListener {
            Toast.makeText(act, "Reproductor: ExoPlayer", Toast.LENGTH_SHORT).show()
        }
        v.findViewById<LinearLayout>(R.id.setParental).setOnClickListener {
            showPinDialog(act) {
                parentalValue.text = if (Store.getPin(act) != null) "PIN activado" else act.getString(R.string.set_parental_sub)
            }
        }
        v.findViewById<LinearLayout>(R.id.setClear).setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(act)
                .setTitle("Borrar listas")
                .setMessage("¿Eliminar todas tus listas guardadas?")
                .setPositiveButton("Borrar") { _, _ ->
                    Store.clearAll(act)
                    Repository.clearCache()
                    onChanged()
                    dlg.dismiss()
                    Toast.makeText(act, "Listas borradas", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        v.findViewById<TextView>(R.id.setClose).setOnClickListener { dlg.dismiss() }
        dlg.show()
    }

    private fun showPinDialog(ctx: Context, onDone: () -> Unit) {
        val input = EditText(ctx).apply {
            hint = "PIN de 4 dígitos (vacío = quitar)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        androidx.appcompat.app.AlertDialog.Builder(ctx)
            .setTitle("Control parental")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val pin = input.text.toString().trim()
                Store.setPin(ctx, pin.ifBlank { null })
                onDone()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /** Lista de episodios de una serie (Xtream). */
    fun showEpisodes(act: MainActivity, source: Source, series: MediaItem) {
        val dlg = BottomSheetDialog(act)
        val v = LayoutInflater.from(act).inflate(R.layout.dialog_episodes, null)
        dlg.setContentView(v)
        v.findViewById<TextView>(R.id.epTitle).text = series.name
        val progress = v.findViewById<View>(R.id.epProgress)
        val list = v.findViewById<RecyclerView>(R.id.epList)
        list.layoutManager = LinearLayoutManager(act)
        dlg.show()

        act.lifecycleScope.launch {
            val eps = withContext(Dispatchers.IO) { Repository.episodes(source, series.id) }
            progress.visibility = View.GONE
            if (eps.isEmpty()) {
                v.findViewById<TextView>(R.id.epTitle).text = "${series.name} · sin episodios"
            }
            list.adapter = EpisodeAdapter(eps) { ep ->
                PlayerActivity.open(act, ep.name, ep.url)
            }
        }
    }
}
