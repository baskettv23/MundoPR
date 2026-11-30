package pr.mundo.tv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import pr.mundo.tv.MainActivity
import pr.mundo.tv.R
import pr.mundo.tv.data.Store

class MoreFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_more, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val act = activity as? MainActivity
        val serverSub = view.findViewById<TextView>(R.id.serverSub)
        val listsSub = view.findViewById<TextView>(R.id.listsSub)
        val usersOnline = view.findViewById<TextView>(R.id.usersOnline)

        fun refresh() {
            val sources = Store.getSources(requireContext())
            serverSub.text = Store.getSelected(requireContext())?.name ?: "Sin lista seleccionada"
            listsSub.text = "${sources.size} listas"
        }
        refresh()
        usersOnline.text = "Mundo PR · v1.0"

        view.findViewById<LinearLayout>(R.id.rowServers).setOnClickListener {
            act?.let { Dialogs.showLists(it) { it.refreshAll(); refresh() } }
        }
        view.findViewById<LinearLayout>(R.id.rowLists).setOnClickListener {
            act?.let { Dialogs.showLists(it) { it.refreshAll(); refresh() } }
        }
        view.findViewById<LinearLayout>(R.id.rowSettings).setOnClickListener {
            act?.let { Dialogs.showSettings(it) { it.refreshAll(); refresh() } }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.let { onViewCreated(it, null) }
    }
}
