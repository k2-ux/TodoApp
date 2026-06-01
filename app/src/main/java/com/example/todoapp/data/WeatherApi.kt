package com.example.todoapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

object WeatherApi {

    private const val BASE = "https://api.openweathermap.org/data/2.5/forecast"

    suspend fun fetchTodayForecast(
        lat: Double,
        lon: Double,
        apiKey: String
    ): Pair<String, List<HourlyWeather>> = withContext(Dispatchers.IO) {

        val url = "$BASE?lat=$lat&lon=$lon&appid=$apiKey&units=metric&cnt=16"
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000

        val responseCode = conn.responseCode
        val body = if (responseCode == HttpURLConnection.HTTP_OK) {
            conn.inputStream.bufferedReader().readText()
        } else {
            val errorBody = conn.errorStream?.bufferedReader()?.readText() ?: ""
            val owmMessage = runCatching {
                JSONObject(errorBody).getString("message")
            }.getOrNull()
            throw Exception(owmMessage ?: "HTTP $responseCode")
        }

        parseForecast(body)
    }

    private fun parseForecast(json: String): Pair<String, List<HourlyWeather>> {
        val root = JSONObject(json)
        val cityName = root.getJSONObject("city").getString("name") + ", " +
                root.getJSONObject("city").getString("country")

        val list = root.getJSONArray("list")
        val hours = mutableListOf<HourlyWeather>()

        for (i in 0 until list.length()) {
            val item = list.getJSONObject(i)
            val dtTxt = item.getString("dt_txt")
            val main = item.getJSONObject("main")
            val w = item.getJSONArray("weather").getJSONObject(0)
            val wind = item.getJSONObject("wind")

            hours += HourlyWeather(
                hour          = formatHour(dtTxt.substring(11, 16)),
                tempCelsius   = main.getDouble("temp"),
                feelsLike     = main.getDouble("feels_like"),
                condition     = w.getString("description").replaceFirstChar { it.uppercase() },
                conditionMain = w.getString("main"),
                iconCode      = w.getString("icon"),
                windSpeed     = wind.getDouble("speed"),
                humidity      = main.getInt("humidity")
            )
        }
        return Pair(cityName, hours)
    }

    private fun formatHour(hhmm: String): String {
        val h = hhmm.split(":")[0].toInt()
        return when {
            h == 0  -> "12 AM"
            h < 12  -> "$h AM"
            h == 12 -> "12 PM"
            else    -> "${h - 12} PM"
        }
    }
}
