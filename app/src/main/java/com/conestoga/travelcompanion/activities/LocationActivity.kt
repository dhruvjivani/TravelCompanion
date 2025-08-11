package com.conestoga.travelcompanion.activities

import android.Manifest
import android.location.Location
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import com.conestoga.travelcompanion.R
import com.conestoga.travelcompanion.database.Destination
import com.conestoga.travelcompanion.utils.LocationHelper
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

class LocationActivity : AppCompatActivity() {

    private lateinit var fused: FusedLocationProviderClient
    private lateinit var tvLocation: TextView
    private lateinit var fabCenterMe: FloatingActionButton

    private var map: com.google.android.gms.maps.GoogleMap? = null
    private var youMarker: Marker? = null
    private var lastLatLng: LatLng? = null
    private var destLatLng: LatLng? = null
    private var cameraFitted = false

    private val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 3000L
    ).setMinUpdateIntervalMillis(1500L).build()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            updateUIWithLocation(loc)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location)
        setupToolbar("Your Location")

        tvLocation = findViewById(R.id.tvCurrentLocation)
        fabCenterMe = findViewById(R.id.fabCenterMe)
        fused = LocationServices.getFusedLocationProviderClient(this)

        (supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment)
            .getMapAsync { gMap ->
                map = gMap
                map?.uiSettings?.isMyLocationButtonEnabled = true
                map?.uiSettings?.isZoomControlsEnabled = true

                if (LocationHelper.ensureLocationPermission(this)) {
                    startLiveLocation()
                }
            }

        if (!LocationHelper.ensureLocationPermission(this)) {
            // Permission flow continues in onRequestPermissionsResult
        }

        fabCenterMe.setOnClickListener {
            lastLatLng?.let { ll ->
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(ll, 16f))
            } ?: Toast.makeText(this, "Location not ready yet", Toast.LENGTH_SHORT).show()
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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LocationHelper.LOCATION_PERMISSION_REQUEST) {
            if (LocationHelper.ensureLocationPermission(this)) {
                startLiveLocation()
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun startLiveLocation() {
        map?.isMyLocationEnabled = true

        fused.lastLocation.addOnSuccessListener { loc ->
            loc?.let { updateUIWithLocation(it) }
        }

        fused.requestLocationUpdates(locationRequest, locationCallback, mainLooper)

        val dest = intent.getSerializableExtra("destination") as? Destination
        dest?.let {
            if (it.latitude != null && it.longitude != null) {
                destLatLng = LatLng(it.latitude!!, it.longitude!!)
                map?.addMarker(MarkerOptions().position(destLatLng!!).title(it.name))
            }
        }
    }

    private fun updateUIWithLocation(loc: Location) {
        val ll = LatLng(loc.latitude, loc.longitude)
        lastLatLng = ll

        tvLocation.text = "📍  ${"%.5f".format(loc.latitude)}, ${"%.5f".format(loc.longitude)}"

        if (youMarker == null) {
            youMarker = map?.addMarker(MarkerOptions().position(ll).title("You"))
            if (destLatLng == null) {
                map?.moveCamera(CameraUpdateFactory.newLatLngZoom(ll, 15f))
            }
        } else {
            youMarker?.position = ll
        }

        val d = destLatLng
        if (!cameraFitted && d != null) {
            val bounds = LatLngBounds.Builder()
                .include(d)
                .include(ll)
                .build()
            map?.setOnMapLoadedCallback {
                map?.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))
            }
            cameraFitted = true
        }
    }

    override fun onPause() {
        super.onPause()
        fused.removeLocationUpdates(locationCallback)
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onResume() {
        super.onResume()
        if (LocationHelper.ensureLocationPermission(this)) {
            fused.requestLocationUpdates(locationRequest, locationCallback, mainLooper)
        }
    }
}
