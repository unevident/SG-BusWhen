package com.example.test

import android.location.Location
import kotlinx.serialization.InternalSerializationApi
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LocationHandler @OptIn(InternalSerializationApi::class) constructor(
    val allStops: Map<String, BusStop>,
    val clientLocation: Location
) {
    fun toRadian(num: Float): Float {
        return (num * (Math.PI / 180)).toFloat()
    }

    @OptIn(InternalSerializationApi::class)
    fun getNearestStops(): List<BusStop> { // Uses Haversine formula to calculate distance based on two lat/long coordinates
        val clientLat = toRadian(clientLocation.latitude.toFloat())
        val clientLong = toRadian(clientLocation.longitude.toFloat())
        var stopOrderedMap = mutableMapOf<Double, BusStop>()
        val returnList = mutableListOf<BusStop>()

        for ((_, stop) in allStops) {
            val latDiff = clientLat - toRadian(stop.lat)
            val longDiff = clientLong - toRadian(stop.long)
            val a = sin(latDiff/2) * sin(latDiff / 2) +
                    cos(clientLat) * cos(stop.lat) *
                    sin(longDiff/2) * sin(longDiff/2)
            val dist =  6371e3 * 2 * atan2(sqrt(a), sqrt(1-a))

            if (dist < 1000) {
                stopOrderedMap.put(dist, stop)
            }
        }
        stopOrderedMap = stopOrderedMap.toSortedMap()
        for ((key, _) in stopOrderedMap) {
            returnList.add(stopOrderedMap[key]!!) // !! ensures getting from map will not return null. Else, throws null error
        }
        return returnList.slice(0..9) // Return only the top 10 entries (10 closest stops to location)
    }
}