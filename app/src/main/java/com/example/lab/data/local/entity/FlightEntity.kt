package com.example.lab.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "flight",
    foreignKeys = [
        ForeignKey(
            entity = AirportEntity::class,
            parentColumns = ["id"],
            childColumns = ["departure_airport_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AirportEntity::class,
            parentColumns = ["id"],
            childColumns = ["arrival_airport_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["departure_airport_id", "arrival_airport_id"], unique = true),
        Index(value = ["departure_airport_id"]),
        Index(value = ["arrival_airport_id"])
    ]
)
data class FlightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    @ColumnInfo(name = "departure_airport_id")
    val departureAirportId: Int,
    @ColumnInfo(name = "arrival_airport_id")
    val arrivalAirportId: Int,
    @ColumnInfo(name = "flight_number")
    val flightNumber: String,
    @ColumnInfo(name = "departure_time")
    val departureTime: String,
    @ColumnInfo(name = "arrival_time")
    val arrivalTime: String
)
