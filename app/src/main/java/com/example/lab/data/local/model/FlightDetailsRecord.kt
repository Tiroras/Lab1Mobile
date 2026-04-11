package com.example.lab.data.local.model

import androidx.room.ColumnInfo

data class FlightDetailsRecord(
    @ColumnInfo(name = "flight_id")
    val id: Int,
    @ColumnInfo(name = "flight_number")
    val flightNumber: String,
    @ColumnInfo(name = "departure_time")
    val departureTime: String,
    @ColumnInfo(name = "arrival_time")
    val arrivalTime: String,
    @ColumnInfo(name = "departure_airport_id")
    val departureAirportId: Int,
    @ColumnInfo(name = "departure_code")
    val departureCode: String,
    @ColumnInfo(name = "departure_name")
    val departureName: String,
    @ColumnInfo(name = "departure_passengers")
    val departurePassengers: Int,
    @ColumnInfo(name = "arrival_airport_id")
    val arrivalAirportId: Int,
    @ColumnInfo(name = "arrival_code")
    val arrivalCode: String,
    @ColumnInfo(name = "arrival_name")
    val arrivalName: String,
    @ColumnInfo(name = "arrival_passengers")
    val arrivalPassengers: Int,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean
)
