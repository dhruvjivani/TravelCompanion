package com.conestoga.travelcompanion.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.conestoga.travelcompanion.R
import com.conestoga.travelcompanion.adapters.DestinationAdapter
import com.conestoga.travelcompanion.viewmodels.DestinationViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var rv: RecyclerView
    private lateinit var adapter: DestinationAdapter
    private lateinit var viewModel: DestinationViewModel

    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private fun currentSort(): String = prefs.getString("sort", "name") ?: "name"
    private fun setSort(sort: String) { prefs.edit().putString("sort", sort).apply() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setupToolbar()

        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application))
            .get(DestinationViewModel::class.java)

        rv = findViewById(R.id.recyclerViewDestinations)
        adapter = DestinationAdapter(mutableListOf()) { destination ->
            val intent = Intent(this, DestinationDetailActivity::class.java)
            intent.putExtra("destination", destination)
            startActivity(intent)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        val fab: FloatingActionButton = findViewById(R.id.fabAddDestination)
        fab.setOnClickListener { startActivity(Intent(this, AddDestinationActivity::class.java)) }

        viewModel.destinations.observe(this) { list ->
            val sorted = when (currentSort()) {
                "country" -> list.sortedBy { it.country.lowercase(Locale.getDefault()) }
                else -> list.sortedBy { it.name.lowercase(Locale.getDefault()) }
            }
            adapter.setData(sorted)
        }

        val itemTouch = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.adapterPosition
                val removed = adapter.removeAt(pos)
                viewModel.delete(removed)
                Toast.makeText(this@MainActivity, "Deleted ${removed.name}", Toast.LENGTH_SHORT).show()
            }
        }
        ItemTouchHelper(itemTouch).attachToRecyclerView(rv)
    }

    private fun setupToolbar() {
        val tb = findViewById<MaterialToolbar>(R.id.topAppBar)
        tb.title = "Travel Companion"
        setSupportActionBar(tb)
        findViewById<com.google.android.material.appbar.AppBarLayout>(R.id.appbar)?.bringToFront()
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        tb.navigationIcon = null
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_location -> {
                startActivity(Intent(this, LocationActivity::class.java))
                true
            }
            R.id.menu_sort_name -> {
                setSort("name")
                viewModel.destinations.value?.let {
                    adapter.setData(it.sortedBy { d -> d.name.lowercase(Locale.getDefault()) })
                }
                Toast.makeText(this, "Sorted by Name", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.menu_sort_country -> {
                setSort("country")
                viewModel.destinations.value?.let {
                    adapter.setData(it.sortedBy { d -> d.country.lowercase(Locale.getDefault()) })
                }
                Toast.makeText(this, "Sorted by Country", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
