package com.example.spotfinder

import Location
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditLocationActivity : AppCompatActivity() {

    private lateinit var dbHelper: LocationDatabaseHelper
    // Use EditText for address so the user can actually edit it
    private lateinit var etAddress: EditText
    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private var locationToEdit: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_location) // Make sure this layout exists

        dbHelper = LocationDatabaseHelper(this)

        // Make sure your XML file has these IDs
        etAddress = findViewById(R.id.tv_editaddress)
        etLatitude = findViewById(R.id.et_editlat)
        etLongitude = findViewById(R.id.et_editlong)
        btnSave = findViewById(R.id.btn_editsave)
        btnCancel = findViewById(R.id.btn_editback)

        // receive serializable object
        locationToEdit = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("location_to_edit", Location::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("location_to_edit") as? Location
        }

        // check if data received
        if (locationToEdit != null) {
            // Populate the fields with the data from the object
            etAddress.setText(locationToEdit!!.address)
            etLatitude.setText(locationToEdit!!.latitude.toString())
            etLongitude.setText(locationToEdit!!.longitude.toString())
        } else {
            // If no data is received, something went wrong. Close the activity.
            Toast.makeText(this, "Error: Could not load location data.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        btnSave.setOnClickListener {
            val updatedAddress = etAddress.text.toString().trim()
            val updatedLatitude = etLatitude.text.toString().toDoubleOrNull()
            val updatedLongitude = etLongitude.text.toString().toDoubleOrNull()

            if (updatedAddress.isBlank() || updatedLatitude == null || updatedLongitude == null) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Create a new Location object WITH THE ORIGINAL ID from the object received
            val updatedLocation = Location(
                id = locationToEdit!!.id,
                address = updatedAddress,
                latitude = updatedLatitude,
                longitude = updatedLongitude
            )

            // Call the update function in the database helper
            val rowsAffected = dbHelper.updateLocation(updatedLocation)

            if (rowsAffected > 0) {
                Toast.makeText(this, "Location updated successfully", Toast.LENGTH_SHORT).show()
                finish() // Go back to MainActivity
            } else {
                Toast.makeText(this, "Update failed. Location not found.", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }
}
