package com.example.lab.domain.model

data class Flight(
    val id: Int,
    val flightNumber: String,
    val departureTime: String,
    val arrivalTime: String,
    val departureAirport: Airport,
    val arrivalAirport: Airport,
    val isFavorite: Boolean
)
