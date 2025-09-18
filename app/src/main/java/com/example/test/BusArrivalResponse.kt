package com.example.test

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import retrofit2.Callback
import retrofit2.Response
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZonedDateTime

data class BusArrivalResponse( // API json response will fit into this
    val BusStopCode: String,
    val Services: List<BusService>
)

data class BusService(
    val ServiceNo: String,
    val Operator: String,
    val NextBus: BusTimingApi,
    val NextBus2: BusTimingApi,
    val NextBus3: BusTimingApi
)

@RequiresApi(Build.VERSION_CODES.O)
fun BusService.toBusTiming(): BusTiming {
    val currDateTime = ZonedDateTime.now()
    val returnTimes = mutableListOf<String>()
    try {
        val nextBusTime = ZonedDateTime.parse(NextBus.EstimatedArrival)
        val nextBusDuration = Duration.between(currDateTime, nextBusTime)
        returnTimes.add(nextBusDuration.toMinutes().toString())
    } catch (e: Exception) {
        Log.d("API", "NextBus.EstimatedArrival parse error for service ".plus(this.ServiceNo))

        returnTimes.add("nil")
    }
    try {
        val nextBusTime2 = ZonedDateTime.parse(NextBus2.EstimatedArrival)
        val nextBusDuration2 = Duration.between(currDateTime, nextBusTime2)
        returnTimes.add(nextBusDuration2.toMinutes().toString())
    } catch (e: Exception) {
        Log.d("API", "NextBus2.EstimatedArrival parse error for service ".plus(this.ServiceNo))
        returnTimes.add("nil")
    }
    try {
        val nextBusTime3 = ZonedDateTime.parse(NextBus3.EstimatedArrival)
        val nextBusDuration3 = Duration.between(currDateTime, nextBusTime3)
        returnTimes.add(nextBusDuration3.toMinutes().toString())
    } catch (e: Exception) {
        Log.d("API", "NextBus3.EstimatedArrival parse error for service ".plus(this.ServiceNo))
        returnTimes.add("nil")
    }
//    val nextBusTime = ZonedDateTime.parse(NextBus.EstimatedArrival)
//    val nextBusTime2 = ZonedDateTime.parse(NextBus2.EstimatedArrival)
//    val nextBusTime3 = ZonedDateTime.parse(NextBus3.EstimatedArrival)
//    val nextBus = Duration.between(currDateTime, nextBusTime)
//    val nextBus2 = Duration.between(currDateTime, nextBusTime2)
//    val nextBus3 = Duration.between(currDateTime, nextBusTime3)
//    val returnTimes = mutableListOf(nextBus.toMinutes().toString(), nextBus2.toMinutes().toString(), nextBus3.toMinutes().toString())
    return BusTiming(ServiceNo, returnTimes)
}

data class BusTimingApi(
    val OriginCode: String?,
    val DestinationCode: String?,
    val EstimatedArrival: String?, // string is ISO8601 format
    val Monitored: Int?,
    val Latitude: String?,
    val Longitude: String?,
    val VisitNumber: String?,
    val Load: String?,
    val Feature: String?,
    val Type: String?
)

data class BusTiming( // Timings for one particular service of a bus stop
    val serviceNo: String,
    val arrivalTimes: MutableList<String> // format this to mins left
)


data class ReturnTimings( // The final output of 1 stop with multiple services
    val id: String,
    val serviceTimes: MutableMap<String, MutableList<String>>
)


@RequiresApi(Build.VERSION_CODES.O)
fun transformResultToReturnTimings(response: BusArrivalResponse): ReturnTimings {
    val result = ReturnTimings(response.BusStopCode, mutableMapOf())
    response.Services.forEach{ service ->
        val servTiming = service.toBusTiming()
        result.serviceTimes.put(servTiming.serviceNo, servTiming.arrivalTimes)
    }
    return result
}
