package com.example.test

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.InternalSerializationApi

//class BusAppViewModel: ViewModel() {
//    private val apiKey = ""
//    private val repo = BusRepo()
//
//    @OptIn(InternalSerializationApi::class)
//    private val _busStops = MutableStateFlow<List<BusStop>>(emptyList())
//    @OptIn(InternalSerializationApi::class)
//    val busStops: StateFlow<List<BusStop>> = _busStops.asStateFlow()
//    private val _isLoading = MutableStateFlow(false)
//    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
//
//    private val _errorMessage = MutableStateFlow<String?>(null)
//    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
//
//    @OptIn(InternalSerializationApi::class)
//    fun getBusArrivalsForStops() {
//        viewModelScope.launch {
//            _isLoading.value = true
//            _errorMessage.value = null
//
//            repo.getBusArrival(busStops)
//        }
//    }
//
//}