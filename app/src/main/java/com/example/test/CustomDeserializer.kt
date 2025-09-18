package com.example.test

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json.Default.decodeFromString
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator

fun readJsonAsset(context: Context, fileName: Int): String? {
    try {
        val inputStream = context.resources.openRawResource(fileName)
        val reader = BufferedReader(InputStreamReader(inputStream))
        val stringBuilder = StringBuilder()
        var line: String?
        while (reader.readLine().also {line = it} != null) {
            stringBuilder.append(line)
        }
        inputStream.close()
        return stringBuilder.toString()
    }
    catch (e: Exception) {
        e.printStackTrace()
        return null
    }

}

@OptIn(InternalSerializationApi::class)
object BusStopMapDeserializer : JsonTransformingSerializer<Map<String, BusStop>>(MapSerializer(String.serializer(), BusStop.serializer())) {

    @OptIn(ExperimentalSerializationApi::class)
    override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element !is JsonObject) throw SerializationException("Expected JsonObject")
        val transformed = buildJsonObject {
            element.forEach { (stopId, jsonValue) ->
                if (jsonValue !is JsonArray || jsonValue.size != 5) {
                    throw SerializationException("Expected array of 5 elements for stop $stopId")
                }
                    // Construct a new JSON object with the stop ID embedded
                put(stopId, buildJsonObject {
                    put("id", stopId)
                    put("long", jsonValue[0])
                    put("lat", jsonValue[1])
                    put("name", jsonValue[2])
                    put("street", jsonValue[3])
                    put("services", jsonValue[4])
                    put("isExpanded", false)
                    put("serviceTimings", null)
                })
            }
        }
        return transformed
    }
}

@OptIn(InternalSerializationApi::class)

fun parseStringToHashMap(jsonString: String): MutableMap<String, BusStop> {
    if (jsonString == "null") {
        throw IllegalArgumentException("Input string is null")
    }
    return decodeFromString(BusStopMapDeserializer, jsonString) as MutableMap<String, BusStop>
}

@OptIn(InternalSerializationApi::class)
fun addServiceTimings(map: MutableMap<String, BusStop>): MutableMap<String, BusStop> {
    for ((_, stop) in map) {
        var serviceTimingsMap = stop.serviceTimings
        if (serviceTimingsMap == null) {
            serviceTimingsMap = mutableMapOf()
        }
        for (serv in stop.services) {
            serviceTimingsMap.put(serv, mutableListOf())
        }
        stop.serviceTimings = serviceTimingsMap
    }
    return map
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun inputStreamToJson(inputStream: InputStream): String {
    return inputStream.use { stream ->
        String(stream.readAllBytes(), StandardCharsets.UTF_8)

    }
}

// For testing parsing
@OptIn(InternalSerializationApi::class)
fun main() {
//    val testParseStringToHashMap= """{"0":[0.0, 1.1, "testName", "testStreet", ["100","101"]], "1":[2.2, 3.3, "newTestName", "newTestStreet", ["200", "201"]]}"""
//    var newMap: MutableMap<String, BusStop> = parseStringToHashMap(testParseStringToHashMap)
//    newMap = addServiceTimings(newMap)
//    println(newMap.map{"busStopID: ${it.key}. Full BusStop details: ${it.value}"})
}