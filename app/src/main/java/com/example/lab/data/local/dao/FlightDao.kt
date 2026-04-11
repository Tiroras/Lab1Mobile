package com.example.lab.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.lab.data.local.model.FlightDetailsRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {
    @Query(
        """
        SELECT
            flight.id AS flight_id,
            flight.flight_number AS flight_number,
            flight.departure_time AS departure_time,
            flight.arrival_time AS arrival_time,
            dep.id AS departure_airport_id,
            dep.iata_code AS departure_code,
            dep.name AS departure_name,
            dep.passengers AS departure_passengers,
            arr.id AS arrival_airport_id,
            arr.iata_code AS arrival_code,
            arr.name AS arrival_name,
            arr.passengers AS arrival_passengers,
            CASE WHEN favorite.id IS NULL THEN 0 ELSE 1 END AS is_favorite
        FROM flight
        INNER JOIN airport AS dep ON dep.id = flight.departure_airport_id
        INNER JOIN airport AS arr ON arr.id = flight.arrival_airport_id
        LEFT JOIN favorite ON favorite.departure_code = dep.iata_code
            AND favorite.destination_code = arr.iata_code
        WHERE UPPER(dep.iata_code) = UPPER(:departureCode)
        ORDER BY arr.passengers DESC, arr.name ASC
        """
    )
    fun observeFlightsFromAirport(departureCode: String): Flow<List<FlightDetailsRecord>>

    @Query(
        """
        SELECT
            flight.id AS flight_id,
            flight.flight_number AS flight_number,
            flight.departure_time AS departure_time,
            flight.arrival_time AS arrival_time,
            dep.id AS departure_airport_id,
            dep.iata_code AS departure_code,
            dep.name AS departure_name,
            dep.passengers AS departure_passengers,
            arr.id AS arrival_airport_id,
            arr.iata_code AS arrival_code,
            arr.name AS arrival_name,
            arr.passengers AS arrival_passengers,
            1 AS is_favorite
        FROM favorite
        INNER JOIN airport AS dep ON dep.iata_code = favorite.departure_code
        INNER JOIN airport AS arr ON arr.iata_code = favorite.destination_code
        INNER JOIN flight ON flight.departure_airport_id = dep.id
            AND flight.arrival_airport_id = arr.id
        ORDER BY dep.name ASC, arr.name ASC
        """
    )
    fun observeFavoriteFlights(): Flow<List<FlightDetailsRecord>>
}
