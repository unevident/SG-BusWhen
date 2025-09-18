package com.example.test
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Headers

interface BusArrivalAPICaller {
    @GET("v3/BusArrival")
    suspend fun getBusArrival(
        @Query("BusStopCode") busStopCode: String,
        @Query("ServiceNo") serviceNo: String?
    ): Response<BusArrivalResponse>
}