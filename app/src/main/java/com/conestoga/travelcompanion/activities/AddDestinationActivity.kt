package com.conestoga.travelcompanion.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.conestoga.travelcompanion.R
import com.conestoga.travelcompanion.database.Destination
import com.conestoga.travelcompanion.viewmodels.DestinationViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddDestinationActivity : AppCompatActivity() {
    private lateinit var etName: EditText
    private lateinit var etCountry: EditText
    private lateinit var etDescription: EditText
    private lateinit var etDate: EditText
    private lateinit var etLat: EditText
    private lateinit var etLng: EditText

    private lateinit var tilName: TextInputLayout
    private lateinit var tilCountry: TextInputLayout

    private lateinit var viewModel: DestinationViewModel
    private var editingDestination: Destination? = null

    private val pickLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val lat = result.data?.getDoubleExtra("picked_lat", Double.NaN)
            val lng = result.data?.getDoubleExtra("picked_lng", Double.NaN)
            if (lat != null && lng != null && !lat.isNaN() && !lng.isNaN()) {
                etLat.setText("%.6f".format(lat))
                etLng.setText("%.6f".format(lng))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_destination)
        setupToolbar("Add Destination")

        etName = findViewById(R.id.etDestinationName)
        etCountry = findViewById(R.id.etCountry)
        etDescription = findViewById(R.id.etDescription)
        etDate = findViewById(R.id.etDate)
        etLat = findViewById(R.id.etLatitude)
        etLng = findViewById(R.id.etLongitude)

        tilName = findViewById(R.id.tilDestinationName)
        tilCountry = findViewById(R.id.tilCountry)

        val btnSave: Button = findViewById(R.id.btnSave)
        val btnPick: Button = findViewById(R.id.btnPickOnMap)

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        ).get(DestinationViewModel::class.java)

        val cal = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        etDate.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                cal.set(y, m, d)
                etDate.setText(dateFormat.format(cal.time))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        (intent.getSerializableExtra("destination") as? Destination)?.let {
            editingDestination = it
            setupToolbar("Edit Destination")
            etName.setText(it.name)
            etCountry.setText(it.country)
            etDescription.setText(it.description ?: "")
            etDate.setText(it.date ?: "")
            etLat.setText(it.latitude?.toString() ?: "")
            etLng.setText(it.longitude?.toString() ?: "")
        }

        btnPick.setOnClickListener {
            pickLauncher.launch(Intent(this, MapPickerActivity::class.java))
        }

        btnSave.setOnClickListener {
            tilName.error = null
            tilCountry.error = null

            val name = etName.text.toString().trim()
            val country = etCountry.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val date = etDate.text.toString().trim()

            var valid = true
            if (name.isEmpty()) { tilName.error = "Required"; valid = false }
            if (country.isEmpty()) { tilCountry.error = "Required"; valid = false }
            if (!valid) return@setOnClickListener

            val lat = etLat.text.toString().trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
            val lng = etLng.text.toString().trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()

            val newDest = if (editingDestination != null) {
                editingDestination!!.copy(
                    name = name,
                    country = country,
                    description = description,
                    date = date,
                    latitude = lat,
                    longitude = lng
                )
            } else {
                Destination(
                    name = name,
                    country = country,
                    description = description,
                    date = date,
                    latitude = lat,
                    longitude = lng
                )
            }

            if (editingDestination != null) viewModel.update(newDest) else viewModel.insert(newDest)
            setResult(RESULT_OK, Intent().putExtra("updated_destination", newDest))
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupToolbar(title: String) {
        val tb = findViewById<MaterialToolbar>(R.id.topAppBar)
        tb.title = title
        setSupportActionBar(tb)
        findViewById<com.google.android.material.appbar.AppBarLayout>(R.id.appbar)?.bringToFront()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        tb.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }
}
