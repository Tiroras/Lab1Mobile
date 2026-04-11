package com.example.lab.data.repository

import com.example.lab.data.local.dao.AirportDao
import com.example.lab.data.local.dao.FavoriteDao
import com.example.lab.data.local.dao.FlightDao
import com.example.lab.data.local.entity.AirportEntity
import com.example.lab.data.local.entity.FavoriteFlightEntity
import com.example.lab.data.local.model.FlightDetailsRecord
import com.example.lab.domain.model.Airport
import com.example.lab.domain.model.Flight
import com.example.lab.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FlightSearchRepositoryImpl(
    private val airportDao: AirportDao,
    private val flightDao: FlightDao,
    private val favoriteDao: FavoriteDao
) : FlightSearchRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> {
        return airportDao.searchAirports(query).map { airports ->
            airports.map(AirportEntity::toDomain)
        }
    }

    override suspend fun resolveAirport(query: String): Airport? {
        return airportDao.resolveAirport(query)?.toDomain()
    }

    override suspend fun getAirportByCode(iataCode: String): Airport? {
        return airportDao.getAirportByCode(iataCode)?.toDomain()
    }

    override fun observeFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        return flightDao.observeFlightsFromAirport(departureCode).map { records ->
            records.map(FlightDetailsRecord::toDomain)
        }
    }

    override fun observeFavoriteFlights(): Flow<List<Flight>> {
        return flightDao.observeFavoriteFlights().map { records ->
            records.map(FlightDetailsRecord::toDomain)
        }
    }

    override suspend fun addFavoriteFlight(departureCode: String, destinationCode: String) {
        favoriteDao.insertFavorite(
            FavoriteFlightEntity(
                departureCode = departureCode,
                destinationCode = destinationCode
            )
        )
    }

    override suspend fun removeFavoriteFlight(departureCode: String, destinationCode: String) {
        favoriteDao.deleteFavorite(departureCode, destinationCode)
    }
}

private fun AirportEntity.toDomain(): Airport {
    return Airport(
        id = id,
        name = name,
        iataCode = iataCode,
        passengers = passengers
    )
}

private fun FlightDetailsRecord.toDomain(): Flight {
    return Flight(
        id = id,
        flightNumber = flightNumber,
        departureTime = departureTime,
        arrivalTime = arrivalTime,
        departureAirport = Airport(
            id = departureAirportId,
            name = departureName,
            iataCode = departureCode,
            passengers = departurePassengers
        ),
        arrivalAirport = Airport(
            id = arrivalAirportId,
            name = arrivalName,
            iataCode = arrivalCode,
            passengers = arrivalPassengers
        ),
        isFavorite = isFavorite
    )
}
