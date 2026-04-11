package com.example.lab.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.lab.data.local.entity.AirportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    @Query(
        """
        SELECT *
        FROM airport
        WHERE iata_code LIKE '%' || UPPER(:query) || '%'
            OR name LIKE '%' || :query || '%' COLLATE NOCASE
        ORDER BY
            CASE
                WHEN UPPER(iata_code) = UPPER(:query) THEN 0
                WHEN iata_code LIKE UPPER(:query) || '%' THEN 1
                WHEN name LIKE :query || '%' COLLATE NOCASE THEN 2
                ELSE 3
            END,
            passengers DESC,
            name ASC
        LIMIT 8
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE UPPER(iata_code) = UPPER(:iataCode) LIMIT 1")
    suspend fun getAirportByCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT *
        FROM airport
        WHERE UPPER(iata_code) = UPPER(:query)
            OR LOWER(name) = LOWER(:query)
            OR iata_code LIKE UPPER(:query) || '%'
            OR name LIKE :query || '%' COLLATE NOCASE
        ORDER BY
            CASE
                WHEN UPPER(iata_code) = UPPER(:query) THEN 0
                WHEN LOWER(name) = LOWER(:query) THEN 1
                WHEN iata_code LIKE UPPER(:query) || '%' THEN 2
                ELSE 3
            END,
            passengers DESC,
            name ASC
        LIMIT 1
        """
    )
    suspend fun resolveAirport(query: String): AirportEntity?
}
