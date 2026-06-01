package com.example.todoapp.ui.weather

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.HourlyWeather
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import android.Manifest

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val state by viewModel.state.collectAsState()

    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    LaunchedEffect(Unit) {
        if (!locationPermissions.allPermissionsGranted) {
            locationPermissions.launchMultiplePermissionRequest()
        }
    }

    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        if (locationPermissions.allPermissionsGranted) {
            viewModel.load()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1A3E), Color(0xFF0F0F1A))
                )
            )
    ) {
        when (val s = state) {
            is WeatherUiState.Idle, is WeatherUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFFBB86FC))
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Fetching weather…",
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            is WeatherUiState.PermissionRequired -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text("📍", fontSize = 64.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Location Permission Required",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Allow location access to see your local weather",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { locationPermissions.launchMultiplePermissionRequest() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC))
                        ) {
                            Icon(Icons.Default.LocationOn, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Grant Permission")
                        }
                    }
                }
            }

            is WeatherUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text("⚠️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            s.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.load() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC))
                        ) {
                            Icon(Icons.Default.Refresh, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            is WeatherUiState.Success -> {
                WeatherContent(
                    city    = s.cityName,
                    current = s.current,
                    hours   = s.hours,
                    onRefresh = { viewModel.load() }
                )
            }
        }
    }
}

@Composable
fun WeatherContent(
    city: String,
    current: HourlyWeather?,
    hours: List<HourlyWeather>,
    onRefresh: () -> Unit
) {
    val gradientColors = current?.conditionBgGradient() ?: listOf(Color(0xFF1A1A3E), Color(0xFF0F0F1A))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Hero section with gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradientColors))
                .padding(top = 32.dp, bottom = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(city, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = onRefresh, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White.copy(0.6f), modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Big emoji icon
                Text(
                    text = current?.conditionEmoji() ?: "🌡️",
                    fontSize = 80.sp
                )

                Spacer(Modifier.height(8.dp))

                // Temperature
                if (current != null) {
                    Text(
                        text = "${current.tempCelsius.toInt()}°C",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = current.condition,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(Modifier.height(20.dp))

                    // Stats row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        WeatherStatItem("💧", "${current.humidity}%", "Humidity")
                        WeatherStatItem("💨", "${current.windSpeed.toInt()} m/s", "Wind")
                        WeatherStatItem("🌡️", "${current.feelsLike.toInt()}°", "Feels like")
                    }
                }
            }
        }

        // Hourly Forecast Card
        if (hours.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.08f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Today's Forecast",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(hours) { h ->
                            HourlyCard(h)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun WeatherStatItem(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.6f))
    }
}

@Composable
fun HourlyCard(hour: HourlyWeather) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.1f),
        modifier = Modifier.width(72.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
        ) {
            Text(
                text = hour.hour,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(0.7f)
            )
            Spacer(Modifier.height(6.dp))
            Text(hour.conditionEmoji(), fontSize = 24.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${hour.tempCelsius.toInt()}°",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ── Helpers ──────────────────────────────────────────────────────────────────

fun HourlyWeather.conditionEmoji(): String = when (conditionMain.lowercase()) {
    "thunderstorm"  -> "⛈️"
    "drizzle"       -> "🌦️"
    "rain"          -> "🌧️"
    "snow"          -> "❄️"
    "mist", "fog", "haze", "smoke", "dust", "sand", "ash" -> "🌫️"
    "squall", "tornado" -> "🌪️"
    "clear"         -> "☀️"
    "clouds"        -> "☁️"
    else            -> "🌡️"
}

fun HourlyWeather.conditionBgGradient(): List<Color> = when (conditionMain.lowercase()) {
    "clear"         -> listOf(Color(0xFF1A6EC7), Color(0xFF0A3D7C))
    "clouds"        -> listOf(Color(0xFF4A5568), Color(0xFF2D3748))
    "rain", "drizzle" -> listOf(Color(0xFF2C5282), Color(0xFF1A365D))
    "thunderstorm"  -> listOf(Color(0xFF2D3748), Color(0xFF1A202C))
    "snow"          -> listOf(Color(0xFF718096), Color(0xFF4A5568))
    else            -> listOf(Color(0xFF2B2D6E), Color(0xFF1A1A3E))
}
