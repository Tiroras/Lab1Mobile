package com.example.lab

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private const val CITY_STORAGE_PREFS = "city_storage"
private const val USER_CITIES_KEY = "user_cities"

class CityStorage(context: Context) {

    private val appContext = context.applicationContext
    private val gson = Gson()
    private val preferences = appContext.getSharedPreferences(
        CITY_STORAGE_PREFS,
        Context.MODE_PRIVATE
    )

    fun loadUserCities(): List<TrackedCity> {
        val json = preferences.getString(USER_CITIES_KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<TrackedCity>>() {}.type
        return runCatching {
            gson.fromJson<List<TrackedCity>>(json, type)
        }.getOrDefault(emptyList())
    }

    fun saveUserCities(cities: List<TrackedCity>) {
        preferences.edit()
            .putString(USER_CITIES_KEY, gson.toJson(cities))
            .apply()
    }
}
