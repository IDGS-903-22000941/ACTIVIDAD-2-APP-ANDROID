package com.plantmonitor.aplicaciondario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    var searchText by remember { mutableStateOf("") }
    val uiState by viewModel.uiState
    val keyboardController = LocalSoftwareKeyboardController.current

    val backgroundColors = when {
        uiState.weather?.main?.temp != null -> {
            val temp = uiState.weather!!.main.temp.roundToInt()
            when {
                temp < 0 -> listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))
                temp < 15 -> listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8))
                temp < 25 -> listOf(Color(0xFF10B981), Color(0xFF34D399))
                temp < 35 -> listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
                else -> listOf(Color(0xFFEF4444), Color(0xFFF87171))
            }
        }
        else -> listOf(Color(0xFF0409E0), Color(0xFF1D44AC))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(backgroundColors))
            .padding(16.dp)
    ) {

        Text(
            text = "Clima",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 24.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Buscar ciudad o país") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (searchText.isNotBlank()) {
                            viewModel.searchWeather(searchText)
                            keyboardController?.hide()
                        }
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Buscando información del clima...")
                        }
                    }
                }
            }

            uiState.error != null -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.Red
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.error!!,
                            color = Color.Red,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            uiState.weather != null -> {
                WeatherCardImproved(weather = uiState.weather!!)
            }

            else -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Busca una ciudad para ver el clima actual",
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCardImproved(weather: WeatherResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF070BAD)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${weather.name}, ${weather.sys.country}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Temperatura principal
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "${weather.main.temp.roundToInt()}°C",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        text = "Sensación: ${weather.main.feels_like.roundToInt()}°C",
                        fontSize = 16.sp,
                        color = Color(0xFF6B7280)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        getWeatherIcon(weather.weather[0].main),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFF0523CD)
                    )
                    Text(
                        text = weather.weather[0].description.replaceFirstChar { it.uppercase() },
                        fontSize = 16.sp,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    WeatherInfoRow("Mín/Máx", "${weather.main.temp_min.roundToInt()}°C / ${weather.main.temp_max.roundToInt()}°C", Icons.Default.Thermostat)
                    WeatherInfoRow("Humedad", "${weather.main.humidity}%", Icons.Default.Water)
                    WeatherInfoRow("Viento", "${weather.wind.speed} km/h", Icons.Default.Air)
                }
            }
        }
    }
}

@Composable
fun WeatherInfoRow(label: String, value: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0x5B000000)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = Color(0xFF6B7280),
                fontSize = 14.sp
            )
        }
        Text(
            text = value,
            color = Color(0xFF1F2937),
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

fun getWeatherIcon(weatherMain: String): ImageVector {
    return when (weatherMain.lowercase()) {
        "clear" -> Icons.Default.WbSunny
        "clouds" -> Icons.Default.Cloud
        "rain" -> Icons.Default.WaterDrop
        "snow" -> Icons.Default.AcUnit
        "thunderstorm" -> Icons.Default.Bolt
        "drizzle" -> Icons.Default.Grain
        "mist", "fog" -> Icons.Default.Visibility
        else -> Icons.Default.WbCloudy
    }
}