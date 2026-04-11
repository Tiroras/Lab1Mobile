package com.example.lab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lab.data.local.dao.AirportDao
import com.example.lab.data.local.dao.FavoriteDao
import com.example.lab.data.local.dao.FlightDao
import com.example.lab.data.local.entity.AirportEntity
import com.example.lab.data.local.entity.FavoriteFlightEntity
import com.example.lab.data.local.entity.FlightEntity

@Database(
    entities = [AirportEntity::class, FlightEntity::class, FavoriteFlightEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FlightSearchDatabase : RoomDatabase() {
    abstract fun airportDao(): AirportDao
    abstract fun flightDao(): FlightDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        private const val DATABASE_NAME = "flight_search.db"

        @Volatile
        private var instance: FlightSearchDatabase? = null

        fun getInstance(context: Context): FlightSearchDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlightSearchDatabase::class.java,
                    DATABASE_NAME
                )
                    .createFromAsset(DATABASE_NAME)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
