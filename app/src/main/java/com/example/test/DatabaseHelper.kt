package com.example.test

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.serialization.InternalSerializationApi

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
        companion object {
            private const val DATABASE_NAME = "stops.db"
            private const val DATABASE_VERSION = 1

            const val TABLE_NAME = "bus_stops"
            const val COLUMN_ID = "id"
            const val COLUMN_NAME = "name"
            const val COLUMN_STREET = "street"
            const val COLUMN_LAT = "lat"
            const val COLUMN_LONG = "long"
            const val COLUMN_SERVICES = "services" // stored as comma-separated string
        }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
            $COLUMN_ID TEXT PRIMARY KEY,
            $COLUMN_NAME TEXT,
            $COLUMN_STREET TEXT,
            $COLUMN_LAT TEXT,
            $COLUMN_LONG TEXT,
            $COLUMN_SERVICES TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    @OptIn(InternalSerializationApi::class)
    fun insertBusStop(busStop: BusStop): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, busStop.id)
            put(COLUMN_NAME, busStop.name)
            put(COLUMN_LAT, busStop.lat)
            put(COLUMN_LONG, busStop.long)
            put(COLUMN_STREET, busStop.street)
            put(COLUMN_SERVICES, busStop.services.joinToString(","))
        }
        val result = db.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }
    @OptIn(InternalSerializationApi::class)
    fun getAllBusStops(): MutableMap<String, BusStop> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            null, // all columns
            null,
            null,
            null,
            null,
            "$COLUMN_NAME ASC" // sort by name
        )

        val busStops = mutableMapOf<String, BusStop>()
        with(cursor) {
            while (moveToNext()) {
                val id = getString(getColumnIndexOrThrow(COLUMN_ID))
                val long = getString(getColumnIndexOrThrow(COLUMN_LONG))
                val lat = getString(getColumnIndexOrThrow(COLUMN_LAT))
                val name = getString(getColumnIndexOrThrow(COLUMN_NAME))
                val streetName = getString(getColumnIndexOrThrow(COLUMN_STREET))
                val servicesStr = getString(getColumnIndexOrThrow(COLUMN_SERVICES))
                var services = if (!servicesStr.isNullOrEmpty()) {
                    servicesStr.split(",").map { it.trim() }
                } else {
                    mutableListOf()
                }
                val serviceTimings = mutableMapOf<String, MutableList<String>>()
                services = services as MutableList<String>
                services.forEach { id ->
                    serviceTimings.put(id, mutableListOf("nil", "nil", "nil"))
                }
                busStops.put(
                    id,
                    BusStop(
                        id = id,
                        long = long.toFloat(),
                        lat = lat.toFloat(),
                        name = name,
                        street = streetName,
                        services = services,
                        isExpanded = false,
                        serviceTimings = serviceTimings
                    )
                )
            }
            close()
        }
        return busStops
    }
    }
