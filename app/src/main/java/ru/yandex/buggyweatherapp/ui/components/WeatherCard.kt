package ru.yandex.buggyweatherapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.utils.WeatherIconMapper

@Composable
fun DetailedWeatherCard(weather: WeatherData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = weather.cityName,
                    style = MaterialTheme.typography.headlineMedium
                )
                
                IconButton(onClick = { /* ViewModel toggle logic */ }) {
                    Icon(
                        imageVector = if (weather.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite"
                    )
                }
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                // ПРИНЦИПЫ COMPOSE: Выкинул AndroidView и ImageView. 
                // Используем AsyncImage (Coil) — это быстрее, надежнее и не течет по памяти.
                AsyncImage(
                    model = "https://openweathermap.org/img/wn/${weather.icon}@2x.png",
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
                
                Text(
                    text = "${weather.temperature.toInt()}°C",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            
            Text(
                text = weather.description.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // ОШИБКА COMPOSE: LazyColumn внутри Column без указания высоты может вести себя странно.
            // Если данных мало, лучше использовать обычный Column.
            Column {
                WeatherDataRow("Feels like", "${weather.feelsLike}°C")
                WeatherDataRow("Min/Max", "${weather.minTemp}°C / ${weather.maxTemp}°C")
                WeatherDataRow("Humidity", "${weather.humidity}%")
                WeatherDataRow("Pressure", "${weather.pressure} hPa")
                WeatherDataRow("Wind", "${weather.windSpeed} m/s")
                WeatherDataRow("Sunrise", WeatherIconMapper.formatTimestamp(weather.sunriseTime))
                WeatherDataRow("Sunset", WeatherIconMapper.formatTimestamp(weather.sunsetTime))
            }
        }
    }
}

@Composable
private fun WeatherDataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
