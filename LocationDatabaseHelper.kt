package com.example.assignment2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class LocationDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "locations.db", null, 5) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE locations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                address TEXT,
                latitude REAL,
                longitude REAL
            )
            """.trimIndent()
        )

        val seedData = listOf(
            MyLocation(address = "Oshawa", latitude = 43.8971, longitude = -78.8658),
            MyLocation(address = "Ajax", latitude = 43.8509, longitude = -79.0204),
            MyLocation(address = "Markham Civic Center", latitude = 43.8561, longitude = -79.3370),
            MyLocation(address = "Scarborough Town Centre", latitude = 43.7750, longitude = -79.2578),
            MyLocation(address = "Downtown Toronto", latitude = 43.6532, longitude = -79.3832)
        )

        seedData.forEach {
            val values = ContentValues().apply {
                put("address", it.address)
                put("latitude", it.latitude)
                put("longitude", it.longitude)
            }
            db.insert("locations", null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS locations")
        onCreate(db)
    }

    fun getAllLocations(): List<MyLocation> {
        val list = mutableListOf<MyLocation>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM locations", null)
        while (cursor.moveToNext()) {
            val location = MyLocation(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                address = cursor.getString(cursor.getColumnIndexOrThrow("address")),
                latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
            )
            list.add(location)
        }
        cursor.close()
        return list
    }

    fun addLocation(location: MyLocation) {
        val values = ContentValues().apply {
            put("address", location.address)
            put("latitude", location.latitude)
            put("longitude", location.longitude)
        }
        val rowId = writableDatabase.insert("locations", null, values)
        Log.d("DB", "Inserted new location with rowId=$rowId")
    }

    fun updateLocation(location: MyLocation) {
        val values = ContentValues().apply {
            put("address", location.address)
            put("latitude", location.latitude)
            put("longitude", location.longitude)
        }
        val rows = writableDatabase.update(
            "locations",
            values,
            "id=?",
            arrayOf(location.id.toString())
        )
        Log.d("DB", "Updated $rows row(s)")
    }

    fun deleteLocation(id: Int) {
        val rows = writableDatabase.delete("locations", "id=?", arrayOf(id.toString()))
        Log.d("DB", "Deleted $rows row(s)")
    }
}
