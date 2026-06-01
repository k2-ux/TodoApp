package com.example.todoapp.ui.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.HourlyWeather
import com.example.todoapp.data.WeatherApi
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class WeatherUiState {
    object Idle : WeatherUiState()
    object Loading : WeatherUiState()
    object PermissionRequired : WeatherUiState()
    data class Success(
        val cityName: String,
        val hours: List<HourlyWeather>,
        val current: HourlyWeather?
    ) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherViewModel(
    private val context: Context,
    private val apiKey: String
) : ViewModel() {

    private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    fun load() {
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasCoarse) {
            _state.value = WeatherUiState.PermissionRequired
            return
        }

        _state.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val location = getCurrentLocation()
                if (location == null) {
                    _state.value = WeatherUiState.Error("Could not determine location.")
                    return@launch
                }
                if (apiKey.isBlank() || apiKey == "YOUR_API_KEY_HERE") {
                    _state.value = WeatherUiState.Error(
                        "Weather API key not set.\nAdd WEATHER_API_KEY=your_key to local.properties."
                    )
                    return@launch
                }
                val (city, hours) = WeatherApi.fetchTodayForecast(
                    location.latitude, location.longitude, apiKey
                )
                _state.value = WeatherUiState.Success(
                    cityName = city,
                    hours    = hours,
                    current  = hours.firstOrNull()
                )
            } catch (e: Exception) {
                _state.value = WeatherUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(): Location? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()
        return try {
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
        } catch (e: Exception) {
            null
        }
    }
}
