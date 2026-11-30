package pr.mundo.tv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import pr.mundo.tv.MainActivity
import pr.mundo.tv.R
import pr.mundo.tv.data.Store
import pr.mundo.tv.model.MediaItem
import pr.mundo.tv.player.PlayerActivity

class FavoritesFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_grid, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val grid = view.findViewById<RecyclerView>(R.id.grid)
        val empty = view.findViewById<TextView>(R.id.empty)
        grid.layoutManager = GridLayoutManager(requireContext(), 3)

        val favs = Store.getFavorites(requireContext())
        if (favs.isEmpty()) {
            empty.visibility = View.VISIBLE
            grid.visibility = View.GONE
        } else {
            empty.visibility = View.GONE
            grid.visibility = View.VISIBLE
            grid.adapter = MediaAdapter(favs, { item -> play(item) }, { item -> remove(item) })
        }
    }

    private fun play(item: MediaItem) {
        val act = activity as? MainActivity ?: return
        if (item.type == MediaItem.TYPE_SERIES && item.url.startsWith("series://")) {
            Store.getSelected(requireContext())?.let { Dialogs.showEpisodes(act, it, item) }
        } else {
            PlayerActivity.open(act, item.name, item.url)
        }
    }

    private fun remove(item: MediaItem) {
        Store.toggleFavorite(requireContext(), item)
        android.widget.Toast.makeText(requireContext(), "Quitado de favoritos", android.widget.Toast.LENGTH_SHORT).show()
        view?.let { onViewCreated(it, null) }
    }
}
