package com.example.assignment2

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: LocationDatabaseHelper
    private lateinit var adapter: LocationAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchInput: EditText
    private var allLocations: List<MyLocation> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = LocationDatabaseHelper(this)

        recyclerView = findViewById(R.id.recyclerView)
        searchInput = findViewById(R.id.searchInput)
        val addFab = findViewById<FloatingActionButton>(R.id.addFab)

        // Load initial data
        loadLocations()

        adapter = LocationAdapter(allLocations) { location ->
            val intent = Intent(this, MapActivity::class.java).apply {
                putExtra("id", location.id)
                putExtra("latitude", location.latitude)
                putExtra("longitude", location.longitude)
                putExtra("address", location.address)
            }
            startActivityForResult(intent, 1001)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Search filter
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val filtered = allLocations.filter {
                    it.address.contains(s.toString(), ignoreCase = true)
                }
                adapter.updateList(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


        addFab.setOnClickListener {
            val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_location, null)
            val addressInput = dialogView.findViewById<EditText>(R.id.addAddress)
            val latInput = dialogView.findViewById<EditText>(R.id.addLatitude)
            val lngInput = dialogView.findViewById<EditText>(R.id.addLongitude)

            AlertDialog.Builder(this)
                .setTitle("Add New Location")
                .setView(dialogView)
                .setPositiveButton("Save") { _, _ ->
                    val newLocation = MyLocation(
                        address = addressInput.text.toString(),
                        latitude = latInput.text.toString().toDoubleOrNull() ?: 0.0,
                        longitude = lngInput.text.toString().toDoubleOrNull() ?: 0.0
                    )
                    dbHelper.addLocation(newLocation)
                    loadLocations()
                    adapter.updateList(allLocations)
                    Toast.makeText(this, "Location added", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun loadLocations() {
        allLocations = dbHelper.getAllLocations()
        if (allLocations.isEmpty()) {
            Toast.makeText(this, "No locations found in database", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            loadLocations()
            adapter.updateList(allLocations)
        }
    }
}
