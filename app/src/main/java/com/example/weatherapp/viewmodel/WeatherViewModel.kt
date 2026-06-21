package com.example.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.launch

sealed class WeatherState {
    object Loading : WeatherState()
    data class Success(val data: WeatherResponse) : WeatherState()
    data class Error(val message: String) : WeatherState()
}

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _weatherState = MutableLiveData<WeatherState>()
    val weatherState: LiveData<WeatherState> = _weatherState

    fun fetchWeather(cityName: String, apiKey: String) {
        _weatherState.value = WeatherState.Loading

        viewModelScope.launch {
            try {
                val response = repository.getWeather(cityName, apiKey)
                if (response.isSuccessful && response.body() != null) {
                    _weatherState.value = WeatherState.Success(response.body()!!)
                } else {
                    _weatherState.value = WeatherState.Error("City not found. Please try again.")
                }
            } catch (e: Exception) {
                _weatherState.value = WeatherState.Error("Network error. Check your internet connection.")
            }
        }
    }
}