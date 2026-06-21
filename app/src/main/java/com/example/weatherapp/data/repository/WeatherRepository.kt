package com.example.weatherapp.data.repository

import com.example.weatherapp.data.api.RetrofitInstance
import com.example.weatherapp.data.model.WeatherResponse
import retrofit2.Response

class WeatherRepository {

    suspend fun getWeather(cityName: String, apiKey: String): Response<WeatherResponse> {
        return RetrofitInstance.api.getWeather(cityName, apiKey)
    }
}