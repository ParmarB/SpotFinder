package com.example.spotfinder


import Location
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddLocationActivity: AppCompatActivity() {

    private lateinit var dbHelper: LocationDatabaseHelper
    private lateinit var etAddress: EditText

    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private var foundAddress: String = ""
    private var foundLatitude: Double = 0.0
    private var foundLongitude: Double = 0.0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_location)

        dbHelper = LocationDatabaseHelper(this)


        etAddress = findViewById(R.id.et_address)
        etLatitude = findViewById(R.id.et_lat)
        etLongitude = findViewById(R.id.et_long)
        btnSave = findViewById(R.id.btn_save)
        btnCancel = findViewById(R.id.btn_back)





        btnSave.setOnClickListener {
            // Get the values from the EditText fields
            foundAddress = etAddress.text.toString()
            foundLatitude = etLatitude.text.toString().toDoubleOrNull() ?: 0.0
            foundLongitude = etLongitude.text.toString().toDoubleOrNull() ?: 0.0

            if (foundAddress.isBlank() || foundLatitude == 0.0 || foundLongitude == 0.0) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener

        }
            //create locatin object and send it to dbHelper for insertion
            val location = Location(0, foundAddress, foundLatitude, foundLongitude)
            dbHelper.insertLocation(location)
            Toast.makeText(this, "Location added", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnCancel.setOnClickListener {
            finish()
        }





    }
}