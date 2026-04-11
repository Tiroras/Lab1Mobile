package com.example.lab.domain.repository

import com.example.lab.domain.model.Airport
import com.example.lab.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun searchAirports(query: String): Flow<List<Airport>>
    suspend fun resolveAirport(query: String): Airport?
    suspend fun getAirportByCode(iataCode: String): Airport?
    fun observeFlightsFromAirport(departureCode: String): Flow<List<Flight>>
    fun observeFavoriteFlights(): Flow<List<Flight>>
    suspend fun addFavoriteFlight(departureCode: String, destinationCode: String)
    suspend fun removeFavoriteFlight(departureCode: String, destinationCode: String)
}
