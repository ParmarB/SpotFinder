package com.example.spotfinder

import Location
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.BufferedReader
import java.io.InputStreamReader

//inherits SQLiteOpenHelper and sends it context, database name and version
class LocationDatabaseHelper(private val context: Context) : SQLiteOpenHelper(context,
    DATABASE_NAME, null, DATABASE_VERSION)
            {

                //static object of the class
                companion object {
                    private const val DATABASE_NAME = "locations.db"
                    private const val DATABASE_VERSION = 2
                    private const val TABLE_NAME = "Locations"
                    private const val COLUMN_ID = "id"
                    private const val COLUMN_ADDRESS = "address"
                    private const val COLUMN_LATITUDE = "latitude"
                    private const val COLUMN_LONGITUDE = "longitude"
                }

                //when database is created
                override fun onCreate(db: SQLiteDatabase?) {
                    val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ADDRESS TEXT UNIQUE,
                $COLUMN_LATITUDE REAL NOT NULL,
                $COLUMN_LONGITUDE REAL NOT NULL
            )
        """.trimIndent()
                    db?.execSQL(createTableQuery)

                    // Populate the database with data from the CSV file
                    populateDatabaseFromCsv(db)
                }



                override fun onUpgrade(
                    db: SQLiteDatabase,
                    oldVersion: Int,
                    newVersion: Int
                ) {
                    db.execSQL("DROP TABLE IF EXISTS Locations")
                    onCreate(db)
                }


                //inputs data from csv file (locations_data.csv) into database
                private fun populateDatabaseFromCsv(db: SQLiteDatabase?) {
                    // We use a transaction to make the bulk insert faster and safer.
                    db?.beginTransaction()
                    try {
                        val inputStream = context.resources.openRawResource(R.raw.locations_data)
                        val reader = BufferedReader(InputStreamReader(inputStream))

                        //splits the strings into tokens with by ','
                        reader.forEachLine { line ->
                            val tokens = line.split(',')
                            // Ensure the line has the correct number of columns
                            if (tokens.size == 3) {
                                val address = tokens[0].trim()
                                val latitude = tokens[1].trim().toDoubleOrNull()
                                val longitude = tokens[2].trim().toDoubleOrNull()
                                //maps tokens to the columns in the table and inserts using content values
                                if (latitude != null && longitude != null) {
                                    val values = ContentValues().apply {
                                        put(COLUMN_ADDRESS, address)
                                        put(COLUMN_LATITUDE, latitude)
                                        put(COLUMN_LONGITUDE, longitude)
                                    }
                                    // Use the db instance provided by onCreate()
                                    db?.insert(TABLE_NAME, null, values)
                                }
                            }
                        }
                        db?.setTransactionSuccessful()
                    } catch (e: Exception) {
                        // Handle exceptions, e.g., file not found or parsing errors
                        e.printStackTrace()
                    } finally {
                        db?.endTransaction()
                    }
                }

                //opens writeable database object and uses content values to insert new row
                fun insertLocation(
                    location: Location
                ){
                    val db = this.writableDatabase
                    val values = ContentValues().apply {
                        put(COLUMN_ADDRESS, location.address)
                        put(COLUMN_LATITUDE, location.latitude)
                        put(COLUMN_LONGITUDE, location.longitude)
                    }
                    db.insert(TABLE_NAME, null, values)
                }

                fun deleteLocation(location: Location){
                    val db = this.writableDatabase
                    val whereClause = "$COLUMN_ID = ?"
                    val whereArgs = arrayOf(location.id.toString())
                    db.delete(TABLE_NAME, whereClause, whereArgs)
                }

                fun updateLocation(location: Location): Int {
                    val db = this.writableDatabase
                    val values = ContentValues().apply {
                        put(COLUMN_ADDRESS, location.address)
                        put(COLUMN_LATITUDE, location.latitude)
                        put(COLUMN_LONGITUDE, location.longitude)
                    }

                    // Updating a row is done by specifying the table, the new values,
                    // and a "where" clause to identify the specific row to update.
                    //use the location's ID to find the correct row.
                    val whereClause = "$COLUMN_ID = ?"
                    val whereArgs = arrayOf(location.id.toString())

                    // The 'update' method returns the number of rows affected.
                    return db.update(TABLE_NAME, values, whereClause, whereArgs)
                }


                fun getSearchedLocation(
                    address: String
                ) : Location? {
                    //open database as readable instance
                    val db = readableDatabase
                    var location: Location? = null

                    //query the database to find any address that matches the address passed in
                    val query = "SELECT * FROM Locations WHERE address = ?"
                    val cursor = db.rawQuery(query, arrayOf(address))

                    //check if the cursors finds a result and move to first row
                    if (cursor.moveToFirst()) {
                        //extract the index of each column
                        val idIndex = cursor.getColumnIndex("id")
                        val addressIndex = cursor.getColumnIndex("address")
                        val latitudeIndex = cursor.getColumnIndex("latitude")
                        val longitudeIndex = cursor.getColumnIndex("longitude")

                        //extract value from the cursor
                        val id = cursor.getInt(idIndex)
                        val foundAddress = cursor.getString(addressIndex)
                        val latitude = cursor.getDouble(latitudeIndex)
                        val longitude = cursor.getDouble(longitudeIndex)

                        //location object made from found address
                        location = Location(id, foundAddress, latitude, longitude)
                    }
                        cursor.close()
                    return location

                    }

                }

