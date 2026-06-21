package com.example.weatherapp.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.weatherapp.databinding.ActivityMainBinding
import com.example.weatherapp.viewmodel.WeatherState
import com.example.weatherapp.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WeatherViewModel by viewModels()

    private val API_KEY = "7a2176b7484f4064e0b61e0c0f38fd13"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupListeners()
        observeViewModel()
        updateTime()
    }

    private fun updateTime() {
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        binding.tvCurrentTime.text = timeFormat.format(Date())
    }

    private fun setupListeners() {
        binding.btnSearch.setOnClickListener { searchWeather() }

        binding.etCityName.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchWeather()
                true
            } else false
        }

        // Quick city buttons
        binding.btnChipMadurai.setOnClickListener { searchCity("Madurai") }
        binding.btnChipChennai.setOnClickListener { searchCity("Chennai") }
        binding.btnChipDelhi.setOnClickListener { searchCity("Delhi") }
        binding.btnChipMumbai.setOnClickListener { searchCity("Mumbai") }
        binding.btnChipLondon.setOnClickListener { searchCity("London") }

        binding.btnBack.setOnClickListener {
            goBackToHome()
        }
    }

    private fun searchCity(city: String) {
        binding.etCityName.setText(city)
        hideKeyboard()
        viewModel.fetchWeather(city, API_KEY)
    }

    private fun searchWeather() {
        val city = binding.etCityName.text.toString().trim()
        if (city.isEmpty()) {
            Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            return
        }
        hideKeyboard()
        viewModel.fetchWeather(city, API_KEY)
    }

    private fun observeViewModel() {
        viewModel.weatherState.observe(this) { state ->
            when (state) {
                is WeatherState.Loading -> showLoading()
                is WeatherState.Success -> showWeather(state)
                is WeatherState.Error -> showError(state.message)
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.layoutWeather.visibility = View.GONE
        binding.layoutDefault.visibility = View.GONE
        binding.tvError.visibility = View.GONE
    }

    private fun showWeather(state: WeatherState.Success) {
        binding.progressBar.visibility = View.GONE
        binding.tvError.visibility = View.GONE
        binding.layoutDefault.visibility = View.GONE
        binding.layoutWeather.visibility = View.VISIBLE

        val data = state.data

        binding.tvCityName.text = "${data.name}, ${data.sys.country}"
        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        binding.tvDate.text = dateFormat.format(Date())
        binding.tvTemperature.text = "${data.main.temp.roundToInt()}°C"
        binding.tvDescription.text = data.weather[0].description
        binding.tvFeelsLike.text = "Feels like ${data.main.feels_like.roundToInt()}°C"
        binding.tvHumidity.text = "${data.main.humidity}%"
        binding.tvWindSpeed.text = "${data.wind.speed} m/s"
        binding.tvMinTemp.text = "${data.main.temp_min.roundToInt()}°C"
        binding.tvMaxTemp.text = "${data.main.temp_max.roundToInt()}°C"

        val iconCode = data.weather[0].icon
        val iconUrl = "https://openweathermap.org/img/wn/${iconCode}@2x.png"
        Glide.with(this).load(iconUrl).into(binding.ivWeatherIcon)

        // Weather tip based on condition
        binding.tvWeatherTip.text = getWeatherTip(data.weather[0].description)

        updateBackgroundByWeather(data.weather[0].description)
    }

    private fun getWeatherTip(description: String): String {
        val desc = description.lowercase()
        return when {
            desc.contains("rain") -> "🌂 Don't forget your umbrella today!"
            desc.contains("clear") -> "😎 Great day to go outside! Don't forget sunscreen."
            desc.contains("cloud") -> "🌥 Cloudy but comfortable. Perfect for a walk!"
            desc.contains("snow") -> "🧥 Bundle up! It's snowing outside."
            desc.contains("thunder") -> "⚡ Stay indoors! Thunderstorm alert."
            desc.contains("mist") || desc.contains("fog") -> "🚗 Drive carefully! Low visibility today."
            desc.contains("wind") -> "💨 It's windy! Hold on to your hat!"
            else -> "🌤 Have a great day! Stay weather-aware."
        }
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.layoutWeather.visibility = View.GONE
        binding.layoutDefault.visibility = View.GONE
        binding.tvError.visibility = View.VISIBLE
        binding.tvError.text = "❌ $message"
    }

    private fun updateBackgroundByWeather(description: String) {
        val desc = description.lowercase()
        val bgColor = when {
            desc.contains("clear") -> "#FF6B35"
            desc.contains("cloud") -> "#4A5568"
            desc.contains("rain") -> "#2B4C7E"
            desc.contains("snow") -> "#A8D8EA"
            desc.contains("thunder") -> "#2D3436"
            desc.contains("mist") || desc.contains("fog") -> "#636E72"
            else -> "#1a1a2e"
        }
        binding.root.setBackgroundColor(android.graphics.Color.parseColor(bgColor))
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun goBackToHome() {
        binding.layoutWeather.visibility = View.GONE
        binding.layoutDefault.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE
        binding.etCityName.setText("")
    }
}