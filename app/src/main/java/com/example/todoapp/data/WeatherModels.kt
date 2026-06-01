package com.example.todoapp.data

/** OpenWeatherMap "forecast" API response shapes (subset we care about). */

data class WeatherResponse(
    val city: CityInfo,
    val list: List<ForecastItem>
)

data class CityInfo(
    val name: String,
    val country: String
)

data class ForecastItem(
    val dt: Long,                         // Unix timestamp (UTC seconds)
    val main: MainWeather,
    val weather: List<WeatherCondition>,
    val wind: Wind,
    val dt_txt: String                    // "yyyy-MM-dd HH:mm:ss"
)

data class MainWeather(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int,
    val temp_min: Double,
    val temp_max: Double
)

data class WeatherCondition(
    val id: Int,
    val main: String,     // "Rain", "Clouds", "Clear" …
    val description: String,
    val icon: String      // OWM icon code, e.g. "10d"
)

data class Wind(
    val speed: Double
)

/** Simple flat model used by UI */
data class HourlyWeather(
    val hour: String,          // "3 PM"
    val tempCelsius: Double,
    val feelsLike: Double,
    val condition: String,
    val conditionMain: String, // "Rain" / "Clear" / "Clouds" …
    val iconCode: String,
    val windSpeed: Double,
    val humidity: Int
)
