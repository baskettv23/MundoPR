package pr.mundo.tv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pr.mundo.tv.MainActivity
import pr.mundo.tv.R
import pr.mundo.tv.data.Repository
import pr.mundo.tv.data.Store
import pr.mundo.tv.model.Category
import pr.mundo.tv.model.Content
import pr.mundo.tv.model.MediaItem
import pr.mundo.tv.player.PlayerActivity

class RowsFragment : Fragment() {

    private var mode: String = MODE_HOME

    companion object {
        const val MODE_HOME = "home"
        const val MODE_LIVE = "live"
        const val MODE_CATALOG = "catalog"
        fun newInstance(mode: String) = RowsFragment().apply {
            arguments = Bundle().apply { putString("mode", mode) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = arguments?.getString("mode") ?: MODE_HOME
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_rows, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val rows = view.findViewById<RecyclerView>(R.id.rows)
        val progress = view.findViewById<View>(R.id.progress)
        val empty = view.findViewById<TextView>(R.id.empty)
        rows.layoutManager = LinearLayoutManager(requireContext())

        val source = Store.getSelected(requireContext())
        if (source == null) {
            progress.visibility = View.GONE
            empty.visibility = View.VISIBLE
            empty.text = getString(R.string.empty_content)
            return
        }

        val cached = Repository.cached(source.id)
        if (cached != null) {
            bind(rows, progress, empty, cached)
        } else {
            progress.visibility = View.VISIBLE
            viewLifecycleOwner.lifecycleScope.launch {
                val content = withContext(Dispatchers.IO) { Repository.load(source) }
                if (!isAdded) return@launch
                bind(rows, progress, empty, content)
            }
        }
    }

    private fun bind(rows: RecyclerView, progress: View, empty: TextView, content: Content) {
        progress.visibility = View.GONE
        val list = buildRows(content)
        if (list.isEmpty()) {
            empty.visibility = View.VISIBLE
            empty.text = "Esta lista no trajo contenido. Revisa la URL o prueba otra."
        } else {
            empty.visibility = View.GONE
            rows.adapter = RowsAdapter(list, { item -> onItemClick(item) }, { item -> toggleFav(item) })
        }
    }

    private fun buildRows(content: Content): List<Category> {
        val hideAdult = Store.isAdultHidden(requireContext())
        fun clean(cats: List<Category>): List<Category> = cats.filter { c ->
            c.items.isNotEmpty() && (!hideAdult || !isAdult(c.name))
        }
        return when (mode) {
            MODE_LIVE -> clean(content.live)
            MODE_CATALOG -> clean(content.movies) + clean(content.series)
            else -> {
                // Inicio: una mezcla ligera de todo.
                (clean(content.movies).take(4) +
                    clean(content.series).take(3) +
                    clean(content.live).take(4))
            }
        }
    }

    private fun isAdult(name: String): Boolean {
        val n = name.lowercase()
        return n.contains("adult") || n.contains("xxx") || n.contains("+18") ||
            n.contains("porn") || n.contains("18+")
    }

    private fun toggleFav(item: MediaItem) {
        val now = Store.toggleFavorite(requireContext(), item)
        android.widget.Toast.makeText(
            requireContext(),
            if (now) "Añadido a favoritos" else "Quitado de favoritos",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun onItemClick(item: MediaItem) {
        val act = activity as? MainActivity ?: return
        if (item.type == MediaItem.TYPE_SERIES && item.url.startsWith("series://")) {
            val source = Store.getSelected(requireContext()) ?: return
            Dialogs.showEpisodes(act, source, item)
        } else {
            PlayerActivity.open(act, item.name, item.url)
        }
    }
}
