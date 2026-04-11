package com.example.lab.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lab.data.local.entity.FavoriteFlightEntity

@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favoriteFlightEntity: FavoriteFlightEntity)

    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :departureCode
            AND destination_code = :destinationCode
        """
    )
    suspend fun deleteFavorite(departureCode: String, destinationCode: String)
}
