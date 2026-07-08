package ru.yandex.buggyweatherapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WeatherIconMapper {
    
    // ПРОИЗВОДИТЕЛЬНОСТЬ: SimpleDateFormat тяжелый объект, лучше кэшировать его или создавать локально, 
    // если не используется ThreadLocal. Здесь создаем один экземпляр.
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    fun formatTimestamp(timestamp: Long): String {
        val date = Date(timestamp * 1000)
        return synchronized(timeFormat) {
            timeFormat.format(date)
        }
    }
    
    // SOLID: Методы ниже нарушают принцип единственной ответственности (SRP), 
    // объединяя форматирование времени, текста и логику UI. 
    // В идеале их нужно разнести по разным классам (Formatter, UiMapper).
    
    fun getWeatherDescription(description: String, temperature: Double): String {
        return "${description.replaceFirstChar { it.uppercase() }}, ${temperature.toInt()}°C"
    }
    
    // Оставлено для совместимости, но требует реализации (возвращают 0)
    fun getWeatherIconResource(iconCode: String): Int = 0
    fun getBackgroundColor(weatherId: Int, temperature: Double): Int = 0
}
