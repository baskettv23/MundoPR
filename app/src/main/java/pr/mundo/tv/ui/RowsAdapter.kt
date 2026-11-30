package pr.mundo.tv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import pr.mundo.tv.R
import pr.mundo.tv.model.Category
import pr.mundo.tv.model.MediaItem

/** Lista vertical de categorías; cada una con su fila horizontal de tarjetas. */
class RowsAdapter(
    private val rows: List<Category>,
    private val onClick: (MediaItem) -> Unit,
    private val onLong: ((MediaItem) -> Unit)? = null
) : RecyclerView.Adapter<RowsAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_row, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val cat = rows[position]
        holder.title.text = cat.name
        holder.list.layoutManager =
            LinearLayoutManager(holder.itemView.context, LinearLayoutManager.HORIZONTAL, false)
        holder.list.adapter = MediaAdapter(cat.items, onClick, onLong)
        holder.list.setRecycledViewPool(pool)
    }

    override fun getItemCount() = rows.size

    private val pool = RecyclerView.RecycledViewPool()

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.rowTitle)
        val list: RecyclerView = v.findViewById(R.id.rowList)
    }
}
