package com.example.spotfinder

import Location
import android.location.Geocoder
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.io.IOException
import java.util.Locale


class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    lateinit var dbHelper: LocationDatabaseHelper
      lateinit var latitude: String
    lateinit var longitude: String
    lateinit var searchbtn: Button
    lateinit var etAddress: EditText
    lateinit var tvLatLng: TextView
    lateinit var deletebtn: Button
    lateinit var updatebtn: Button
    lateinit var addbtn: Button
    lateinit var mMap: GoogleMap


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        dbHelper = LocationDatabaseHelper(this)

       // dbHelper.insertLocation(Location(0, "123 Main St",37.7749,-122.4194))



        //assign views
        searchbtn = findViewById(R.id.btn_Search)
        etAddress = findViewById(R.id.et_Address)
        tvLatLng = findViewById(R.id.tv_LatLng)
        deletebtn = findViewById(R.id.btn_Delete)
        updatebtn = findViewById(R.id.btn_Update)
        addbtn = findViewById(R.id.btn_Add)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)




        searchbtn.setOnClickListener {
          val  addressToSearch = etAddress.text.toString()

            if (addressToSearch.isBlank()) {
                Toast.makeText(this, "Please enter an address to search", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            searchAddressOnline(addressToSearch)
             val foundLocation = dbHelper.getSearchedLocation(addressToSearch)

            if (foundLocation != null) {
                // Success: Update the UI with the found data
                latitude = foundLocation.latitude.toString()
                longitude = foundLocation.longitude.toString()
                tvLatLng.text = "Latitude: $latitude, Longitude: $longitude"
                Toast.makeText(this, "Location found!", Toast.LENGTH_SHORT).show()
                searchAddressOnline(addressToSearch)
            } else {
                // Failure: Clear the text and inform the user
                tvLatLng.text = "" // Clear previous results
                Toast.makeText(this, "'$addressToSearch' not found in the database", Toast.LENGTH_SHORT).show()
            }

        }

        deletebtn.setOnClickListener {
            val addressToDelete = etAddress.text.toString()
            if (addressToDelete.isBlank()) {
                Toast.makeText(this, "Please enter an address to delete", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val locationToDelete: Location? = dbHelper.getSearchedLocation(addressToDelete)

            if (locationToDelete != null) {
                dbHelper.deleteLocation(locationToDelete)
                Toast.makeText(this, "$addressToDelete Location deleted", Toast.LENGTH_SHORT).show()
                etAddress.text.clear()
                tvLatLng.text = ""
            } else {
                Toast.makeText(
                    this,
                    "$addressToDelete not found in the database",
                    Toast.LENGTH_SHORT
                ).show()
            }

        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Default location: Ontario Tech University
        val tru = LatLng(43.94580, -78.89672)
        mMap.addMarker(MarkerOptions().position(tru).title("Ontario Tech University"))
//        Zoom levels in Google Maps range roughly from 2 (world) → 21+ (building).
//        14f is typically at city/street level, showing streets and local area clearly.
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(tru, 14f))
    }

    private fun searchAddressOnline(address: String) {
        Thread {
            try {
                val geocoder = Geocoder(this@MainActivity, Locale.getDefault())
                val results = geocoder.getFromLocationName(address, 1)

                runOnUiThread {
                    if (!results.isNullOrEmpty()) {
                        val location = results[0]
                        val latLng = LatLng(location.latitude, location.longitude)

                        // Show marker on the map
                        mMap.clear()
                        mMap.addMarker(MarkerOptions().position(latLng).title(address))
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

                        // Update TextView with latitude and longitude
                        tvLatLng.text = "Latitude: ${location.latitude}, Longitude: ${location.longitude}"

                    } else {
                        tvLatLng.text = ""
                        Toast.makeText(this, "Address not found", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: IOException) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}