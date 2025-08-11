package com.conestoga.travelcompanion.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.conestoga.travelcompanion.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.appbar.MaterialToolbar

class MapPickerActivity : AppCompatActivity() {

    private var map: com.google.android.gms.maps.GoogleMap? = null
    private var marker: Marker? = null
    private var picked: LatLng? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_picker)

        val tb = findViewById<MaterialToolbar>(R.id.topAppBar)
        tb.title = "Pick Location"
        setSupportActionBar(tb)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        tb.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        (supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment)
            .getMapAsync { gMap ->
                map = gMap
                val start = LatLng(20.0, 0.0)
                gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(start, 2f))

                gMap.setOnMapLongClickListener { ll ->
                    picked = ll
                    if (marker == null) {
                        marker = gMap.addMarker(MarkerOptions().position(ll).title("Selected"))
                    } else {
                        marker?.position = ll
                    }
                    gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(ll, 6f))
                }
            }

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabConfirm)
            .setOnClickListener {
                val p = picked
                if (p != null) {
                    setResult(RESULT_OK, intent.apply {
                        putExtra("picked_lat", p.latitude)
                        putExtra("picked_lng", p.longitude)
                    })
                }
                finish()
            }
    }
}
