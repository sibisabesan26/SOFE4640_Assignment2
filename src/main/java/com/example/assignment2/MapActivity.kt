package com.example.assignment2

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var dbHelper: LocationDatabaseHelper
    private val markerMap = mutableMapOf<Marker, MyLocation>()

    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var address: String = ""
    private var id: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Map View"

        dbHelper = LocationDatabaseHelper(this)

        latitude = intent.getDoubleExtra("latitude", 0.0)
        longitude = intent.getDoubleExtra("longitude", 0.0)
        address = intent.getStringExtra("address") ?: "Unknown Location"
        id = intent.getIntExtra("id", 0)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        val location = LatLng(latitude, longitude)
        val marker = map.addMarker(
            MarkerOptions()
                .position(location)
                .title(address)
                .snippet("Lat: $latitude, Lng: $longitude")
        )

        marker?.let {
            val loc = MyLocation(id = id, address = address, latitude = latitude, longitude = longitude)
            markerMap[it] = loc
        }

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 12f))

        map.setOnMarkerClickListener { clickedMarker ->
            val loc = markerMap[clickedMarker]
            if (loc != null) {
                showEditDeleteDialog(loc, clickedMarker)
            }
            true
        }
    }

    private fun showEditDeleteDialog(location: MyLocation, marker: Marker) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_location, null)
        val addressInput = dialogView.findViewById<EditText>(R.id.editAddress)
        val latInput = dialogView.findViewById<EditText>(R.id.editLatitude)
        val lngInput = dialogView.findViewById<EditText>(R.id.editLongitude)

        addressInput.setText(location.address)
        latInput.setText(location.latitude.toString())
        lngInput.setText(location.longitude.toString())

        AlertDialog.Builder(this)
            .setTitle("Edit or Delete Location")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val updatedLocation = MyLocation(
                    id = location.id,
                    address = addressInput.text.toString(),
                    latitude = latInput.text.toString().toDoubleOrNull() ?: location.latitude,
                    longitude = lngInput.text.toString().toDoubleOrNull() ?: location.longitude
                )
                dbHelper.updateLocation(updatedLocation)

                marker.position = LatLng(updatedLocation.latitude, updatedLocation.longitude)
                marker.title = updatedLocation.address
                marker.snippet = "Lat: ${updatedLocation.latitude}, Lng: ${updatedLocation.longitude}"
                markerMap[marker] = updatedLocation

                Toast.makeText(this, "Location updated", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
            }
            .setNegativeButton("Delete") { _, _ ->
                dbHelper.deleteLocation(location.id)
                marker.remove()
                markerMap.remove(marker)

                Toast.makeText(this, "Location deleted", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        setResult(RESULT_OK)
        finish()
        return true
    }
}
