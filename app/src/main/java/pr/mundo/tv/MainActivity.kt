package pr.mundo.tv

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import pr.mundo.tv.data.Store
import pr.mundo.tv.ui.Dialogs
import pr.mundo.tv.ui.FavoritesFragment
import pr.mundo.tv.ui.MoreFragment
import pr.mundo.tv.ui.RowsFragment
import pr.mundo.tv.ui.SearchFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var serverName: TextView
    private var currentNavId = R.id.nav_home

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        serverName = findViewById(R.id.serverName)
        bottomNav = findViewById(R.id.bottomNav)

        findViewById<LinearLayout>(R.id.btnServer).setOnClickListener {
            Dialogs.showLists(this) { refreshAll() }
        }
        findViewById<TextView>(R.id.btnAddM3u).setOnClickListener {
            Dialogs.showAddList(this) { refreshAll() }
        }
        findViewById<ImageView>(R.id.btnSearch).setOnClickListener {
            showContent(SearchFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            currentNavId = item.itemId
            showContent(fragmentFor(item.itemId))
            true
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_home
        }
        updateServerLabel()
    }

    private fun fragmentFor(id: Int): Fragment = when (id) {
        R.id.nav_live -> RowsFragment.newInstance(RowsFragment.MODE_LIVE)
        R.id.nav_catalog -> RowsFragment.newInstance(RowsFragment.MODE_CATALOG)
        R.id.nav_fav -> FavoritesFragment()
        R.id.nav_more -> MoreFragment()
        else -> RowsFragment.newInstance(RowsFragment.MODE_HOME)
    }

    private fun showContent(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.content, fragment)
            .commitAllowingStateLoss()
    }

    /** Vuelve a cargar la pantalla actual y actualiza la etiqueta del servidor. */
    fun refreshAll() {
        updateServerLabel()
        showContent(fragmentFor(currentNavId))
    }

    private fun updateServerLabel() {
        val sel = Store.getSelected(this)
        serverName.text = sel?.name ?: getString(R.string.change_server)
    }
}
