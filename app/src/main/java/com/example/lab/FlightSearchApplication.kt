package com.example.lab

import android.app.Application
import com.example.lab.data.local.FlightSearchDatabase
import com.example.lab.data.preferences.DataStoreSearchPreferencesRepository
import com.example.lab.data.repository.FlightSearchRepositoryImpl
import com.example.lab.domain.repository.FlightSearchRepository
import com.example.lab.domain.repository.SearchPreferencesRepository

class FlightSearchApplication : Application() {
    val database: FlightSearchDatabase by lazy { FlightSearchDatabase.getInstance(this) }

    val flightSearchRepository: FlightSearchRepository by lazy {
        FlightSearchRepositoryImpl(
            airportDao = database.airportDao(),
            flightDao = database.flightDao(),
            favoriteDao = database.favoriteDao()
        )
    }

    val searchPreferencesRepository: SearchPreferencesRepository by lazy {
        DataStoreSearchPreferencesRepository(this)
    }
}
