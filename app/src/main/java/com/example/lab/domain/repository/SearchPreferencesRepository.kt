package com.example.lab.domain.repository

import kotlinx.coroutines.flow.Flow

interface SearchPreferencesRepository {
    fun observeLastSelectedAirportCode(): Flow<String?>
    suspend fun saveLastSelectedAirportCode(iataCode: String)
    suspend fun clearLastSelectedAirportCode()
}
