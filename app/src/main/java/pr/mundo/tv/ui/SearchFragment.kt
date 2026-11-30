package pr.mundo.tv.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pr.mundo.tv.MainActivity
import pr.mundo.tv.R
import pr.mundo.tv.data.Repository
import pr.mundo.tv.data.Store
import pr.mundo.tv.model.MediaItem
import pr.mundo.tv.player.PlayerActivity

class SearchFragment : Fragment() {

    private val all = ArrayList<MediaItem>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_search, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val input = view.findViewById<EditText>(R.id.searchInput)
        val grid = view.findViewById<RecyclerView>(R.id.grid)
        grid.layoutManager = GridLayoutManager(requireContext(), 3)

        val source = Store.getSelected(requireContext()) ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val content = withContext(Dispatchers.IO) { Repository.load(source) }
            all.clear()
            content.live.forEach { all.addAll(it.items) }
            content.movies.forEach { all.addAll(it.items) }
            content.series.forEach { all.addAll(it.items) }
        }

        input.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(sq: Editable?) {
                val q = sq?.toString()?.trim()?.lowercase() ?: ""
                val result = if (q.length < 2) emptyList()
                else all.filter { it.name.lowercase().contains(q) }.take(120)
                grid.adapter = MediaAdapter(result, { item -> play(item) })
            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
    }

    private fun play(item: MediaItem) {
        val act = activity as? MainActivity ?: return
        if (item.type == MediaItem.TYPE_SERIES && item.url.startsWith("series://")) {
            Store.getSelected(requireContext())?.let { Dialogs.showEpisodes(act, it, item) }
        } else {
            PlayerActivity.open(act, item.name, item.url)
        }
    }
}
