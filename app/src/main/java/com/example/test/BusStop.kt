package com.example.test

import kotlinx.serialization.Serializable

@Serializable
@kotlinx.serialization.InternalSerializationApi
data class BusStop(
    val id: String,
    val long: Float,
    val lat: Float,
    val name: String,
    val street: String,
//    val services: MutableMap<String, MutableList<String>>,
    val services: MutableList<String>,
    var isExpanded: Boolean,
    var serviceTimings: MutableMap<String, MutableList<String>>?
) {
    companion object {
//        private var lastStopId = 0
        //test function to create stops for recyclerview
        fun createTestStops(numStops: Int): List<BusStop> {
            val stops = ArrayList<BusStop>()
            for (i in 0..numStops) {
//                stops.add(BusStop(i.toString(),0F,0F,"testStop".plus(i.toString()),"testStreet".plus(i.toString()), mutableMapOf<String, MutableList<String>>("1" to mutableListOf("2", "4", "6"), "2" to mutableListOf("3", "6", "9") ), false))
                stops.add(BusStop(i.toString(),0F,0F,"testStop".plus(i.toString()),"testStreet".plus(i.toString()), mutableListOf("101", "102"), false, serviceTimings = mutableMapOf()))

            }
            return stops
        }
    }
}


