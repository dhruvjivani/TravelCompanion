package com.conestoga.travelcompanion.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.conestoga.travelcompanion.R
import com.conestoga.travelcompanion.database.Destination
import com.conestoga.travelcompanion.network.CountryRetrofit
import com.conestoga.travelcompanion.viewmodels.DestinationViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class DestinationDetailActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvCountry: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvDate: TextView
    private lateinit var btnDelete: Button
    private lateinit var btnInfo: Button
    private lateinit var btnEdit: Button
    private lateinit var btnShowOnMap: Button

    private lateinit var viewModel: DestinationViewModel
    private var destination: Destination? = null

    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val updated = result.data?.getSerializableExtra("updated_destination") as? Destination
            updated?.let {
                destination = it
                bindUI(it)
                setupMap(it)
                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_destination_detail)
        setupToolbar("Destination Details")

        tvName = findViewById(R.id.tvDestinationName)
        tvCountry = findViewById(R.id.tvDestinationCountry)
        tvDescription = findViewById(R.id.tvDestinationDescription)
        tvDate = findViewById(R.id.tvDateAdded)
        btnDelete = findViewById(R.id.btnDelete)
        btnInfo = findViewById(R.id.btnFetchFact)
        btnEdit = findViewById(R.id.btnEdit)
        btnShowOnMap = findViewById(R.id.btnShowOnMap)

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        ).get(DestinationViewModel::class.java)

        destination = intent.getSerializableExtra("destination") as? Destination
        destination?.let {
            bindUI(it)
            setupMap(it)
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Are you sure you want to delete this destination?")
                .setPositiveButton("Yes") { _, _ ->
                    destination?.let { d ->
                        viewModel.delete(d)
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }

        btnEdit.setOnClickListener {
            destination?.let { d ->
                val i = Intent(this, AddDestinationActivity::class.java)
                i.putExtra("destination", d)
                editLauncher.launch(i)
            }
        }

        btnInfo.setOnClickListener { fetchCountryInfo() }

        btnShowOnMap.setOnClickListener {
            destination?.let { d ->
                startActivity(Intent(this, LocationActivity::class.java).apply {
                    putExtra("destination", d)
                })
            }
        }
    }

    private fun bindUI(d: Destination) {
        tvName.text = d.name
        tvCountry.text = d.country
        tvDescription.text = d.description ?: "No description"
        tvDate.text = d.date ?: "No date"
    }

    private fun setupToolbar(title: String) {
        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.title = title
        setSupportActionBar(toolbar)
        findViewById<com.google.android.material.appbar.AppBarLayout>(R.id.appbar)?.bringToFront()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupMap(dest: Destination) {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync { googleMap ->
            if (dest.latitude != null && dest.longitude != null) {
                val pos = com.google.android.gms.maps.model.LatLng(dest.latitude!!, dest.longitude!!)
                googleMap.clear()
                googleMap.addMarker(
                    com.google.android.gms.maps.model.MarkerOptions()
                        .position(pos).title(dest.name)
                )
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 8f))
            } else {
                googleMap.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        com.google.android.gms.maps.model.LatLng(0.0, 0.0), 1f
                    )
                )
            }
        }
    }

    private fun fetchCountryInfo() {
        val country = destination?.country?.trim().orEmpty()
        if (country.isEmpty()) {
            Toast.makeText(this, "No country name", Toast.LENGTH_SHORT).show()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resp = CountryRetrofit.api.getCountryInfo(country)
                val body = resp.body()
                val info = if (resp.isSuccessful && !body.isNullOrEmpty()) body.first() else null

                val msg = if (info != null) {
                    val name = info.name?.official ?: info.name?.common ?: country
                    val cap = info.capital?.firstOrNull() ?: "N/A"
                    val pop = info.population?.let { NumberFormat.getInstance(Locale.getDefault()).format(it) } ?: "N/A"
                    val area = info.area?.let { "${NumberFormat.getInstance(Locale.getDefault()).format(it)} km²" } ?: "N/A"
                    "Country: $name\nCapital: $cap\nPopulation: $pop\nArea: $area"
                } else {
                    "No info available."
                }

                withContext(Dispatchers.Main) {
                    AlertDialog.Builder(this@DestinationDetailActivity)
                        .setTitle("Country Info")
                        .setMessage(msg)
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@DestinationDetailActivity,
                        "Network error: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
