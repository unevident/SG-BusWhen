package com.example.test

@kotlinx.serialization.InternalSerializationApi
data class ServiceRoute(
    val service: String,
    val route: List<String>,
)
