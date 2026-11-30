package pr.mundo.tv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pr.mundo.tv.R
import pr.mundo.tv.model.Source

/** Lista de servidores/listas: tocar para seleccionar, papelera para borrar. */
class ServerAdapter(
    private val items: List<Source>,
    private val selectedId: String?,
    private val onSelect: (Source) -> Unit,
    private val onDelete: (Source) -> Unit
) : RecyclerView.Adapter<ServerAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_server, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        holder.name.text = s.name
        val kind = if (s.type == "xtream") "Xtream" else "M3U"
        holder.info.text = buildString {
            append("Activo")
            if (s.region.isNotBlank()) append(" · ").append(s.region)
            append(" · ").append(kind)
        }
        holder.check.visibility = if (s.id == selectedId) View.VISIBLE else View.GONE
        holder.itemView.setOnClickListener { onSelect(s) }
        holder.delete.setOnClickListener { onDelete(s) }
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.srvName)
        val info: TextView = v.findViewById(R.id.srvInfo)
        val check: TextView = v.findViewById(R.id.srvSelected)
        val delete: ImageView = v.findViewById(R.id.srvDelete)
    }
}
