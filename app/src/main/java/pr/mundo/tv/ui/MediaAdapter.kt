package pr.mundo.tv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import pr.mundo.tv.R
import pr.mundo.tv.model.MediaItem

/** Tarjetas horizontales o de cuadrícula: canales (logo) o pósters (películas/series). */
class MediaAdapter(
    private val items: List<MediaItem>,
    private val onClick: (MediaItem) -> Unit,
    private val onLong: ((MediaItem) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_CHANNEL = 0
    private val TYPE_POSTER = 1

    override fun getItemViewType(position: Int): Int =
        if (items[position].type == MediaItem.TYPE_LIVE) TYPE_CHANNEL else TYPE_POSTER

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_CHANNEL)
            ChannelVH(inf.inflate(R.layout.item_channel, parent, false))
        else PosterVH(inf.inflate(R.layout.item_poster, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is ChannelVH) {
            holder.name.text = item.name
            if (!item.logo.isNullOrBlank())
                holder.logo.load(item.logo) { placeholder(R.drawable.ic_live); error(R.drawable.ic_live) }
            else holder.logo.setImageResource(R.drawable.ic_live)
            holder.itemView.setOnClickListener { onClick(item) }
            holder.itemView.setOnLongClickListener { onLong?.invoke(item); onLong != null }
        } else if (holder is PosterVH) {
            holder.name.text = item.name
            if (!item.logo.isNullOrBlank())
                holder.poster.load(item.logo) { placeholder(R.drawable.bg_thumb); error(R.drawable.bg_thumb) }
            else holder.poster.setImageResource(R.drawable.bg_thumb)
            holder.itemView.setOnClickListener { onClick(item) }
            holder.itemView.setOnLongClickListener { onLong?.invoke(item); onLong != null }
        }
    }

    override fun getItemCount() = items.size

    class ChannelVH(v: View) : RecyclerView.ViewHolder(v) {
        val logo: ImageView = v.findViewById(R.id.logo)
        val name: TextView = v.findViewById(R.id.name)
    }
    class PosterVH(v: View) : RecyclerView.ViewHolder(v) {
        val poster: ImageView = v.findViewById(R.id.poster)
        val name: TextView = v.findViewById(R.id.name)
    }
}
