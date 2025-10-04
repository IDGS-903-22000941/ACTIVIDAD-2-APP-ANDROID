package com.plantmonitor.aplicaciondario

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherRepository {
    private val api = Retrofit.Builder()
        .baseUrl(WeatherApi.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    suspend fun getWeather(cityName: String): Result<WeatherResponse> {
        return try {
            val response = api.getCurrentWeather(
                cityName = cityName,
                apiKey = WeatherApi.API_KEY
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}