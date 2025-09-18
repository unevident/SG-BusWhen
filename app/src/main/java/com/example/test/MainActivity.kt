package com.example.test

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.OnTokenCanceledListener
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.internal.readJson
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.AccessController.getContext


class MainActivity : ComponentActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var clientLocation: Location

    @OptIn(InternalSerializationApi::class)
    private lateinit var listClosestStops: List<BusStop>

    private lateinit var locationHandler: LocationHandler

    @OptIn(InternalSerializationApi::class)

    private lateinit var stopsMap: MutableMap<String, BusStop>
    private val dbHelper = DatabaseHelper(this)
    private var hasPermissions = false
    private val REQUEST_FINE_LOCATION = 10

    private lateinit var adapter: CustomAdapter
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    object RetrofitClient {
        private const val BASE_URL = "https://datamall2.mytransport.sg/ltaodataservice"
        val api: BusArrivalAPICaller by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BusArrivalAPICaller::class.java)
        }
    }


    @OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onCreate(savedInstanceState: Bundle?) {
        hasPermissions = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        // If first time, load from JSON and store in db
        if (dbHelper.getAllBusStops().isEmpty()) {
//            val jsonString = assets.open("stops_final.json").bufferedReader().use {it.readText()}
            val stopsJson = readJsonAsset(this, R.raw.final_stops)
            val json = Json { ignoreUnknownKeys = true }
            stopsMap = json.decodeFromString(
                BusStopMapDeserializer,
                stopsJson!!
            ).toMutableMap()
            for (stop in stopsMap.values) {
                dbHelper.insertBusStop(stop)
            }
            Log.d("Database", "Database created")
        }


        if (!hasPermissions) {
            Toast.makeText(this, "Please allow location permissions", Toast.LENGTH_SHORT).show()
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_FINE_LOCATION
            )
            listClosestStops = emptyList()
        } else {
            listClosestStops = mutableListOf()
            stopsMap = dbHelper.getAllBusStops()
//            Log.d("Database", "StopsMap initialized. Proof:")
//            Log.d("Database", "78251: ".plus(stopsMap["78251"]))
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            Log.d("Location", "FusedLocationClient Initialized")
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                object : CancellationToken() {
                    override fun onCanceledRequested(p0: OnTokenCanceledListener) =
                        CancellationTokenSource().token

                    override fun isCancellationRequested() = false
                })
                .addOnSuccessListener { location: Location? ->
                    if (location == null) {
                        Toast.makeText(this, "Unable to get current location.", Toast.LENGTH_SHORT)
                            .show()
                        Log.d("Location", "Location was null")
                    } else {
                        clientLocation = location
                        locationHandler = LocationHandler(stopsMap, clientLocation)
                        listClosestStops = locationHandler.getNearestStops()
                        Toast.makeText(this, "Location successfully obtained.", Toast.LENGTH_SHORT)
                            .show()
                    }

                }
        }


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        swipeRefreshLayout.setOnRefreshListener {
            fetchBusStops()
        }

        val rvStops: RecyclerView = findViewById(R.id.rvStops)
        adapter = CustomAdapter(listClosestStops)
        rvStops.adapter = adapter
        rvStops.layoutManager = LinearLayoutManager(this)

        fetchBusStops() // this is here so that bus stops are available upon launching app

    }

    @OptIn(InternalSerializationApi::class)
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun fetchBusStops() { // Fetches client location and returns bus stops closest to location
        lifecycleScope.launch {
            swipeRefreshLayout.isRefreshing = true
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                object : CancellationToken() {
                    override fun onCanceledRequested(p0: OnTokenCanceledListener) =
                        CancellationTokenSource().token

                    override fun isCancellationRequested() = false
                })
                .addOnSuccessListener { location: Location? ->
                    if (location == null) {
                        Log.d("Location", "Location was null")
                    } else {
                        clientLocation = location
                        locationHandler = LocationHandler(stopsMap, clientLocation)
                        listClosestStops = locationHandler.getNearestStops()

                        adapter.updateData(listClosestStops)
                    }
                    swipeRefreshLayout.isRefreshing = false

                }
        }
    }
}