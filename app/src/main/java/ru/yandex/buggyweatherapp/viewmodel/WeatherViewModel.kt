package ru.yandex.buggyweatherapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.repository.LocationRepository
import ru.yandex.buggyweatherapp.repository.WeatherRepository
import java.util.Timer
import java.util.TimerTask

// АРХИТЕКТУРА: Используем AndroidViewModel для доступа к Application context без утечек памяти.
class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    
    // SOLID: Репозитории должны внедряться, но для примера инициализируем их здесь правильно.
    private val weatherRepository = WeatherRepository()
    private val locationRepository = LocationRepository(application)
    
    val weatherData = MutableLiveData<WeatherData>()
    val currentLocation = MutableLiveData<Location>()
    val isLoading = MutableLiveData<Boolean>()
    val error = MutableLiveData<String>()
    val cityName = MutableLiveData<String>()
    
    // УТЕЧКА РЕСУРСОВ: Заменяем Timer на корутину в viewModelScope для автоматической отмены.
    private var refreshJob: Job? = null
    
    fun initialize() {
        if (weatherData.value == null) {
            fetchCurrentLocationWeather()
            startAutoRefresh()
        }
    }
    
    fun fetchCurrentLocationWeather() {
        isLoading.value = true
        error.value = null
        
        locationRepository.getCurrentLocation { location ->
            if (location != null) {
                currentLocation.value = location
                cityName.value = locationRepository.getCityNameFromLocation(location)
                getWeatherForLocation(location)
            } else {
                isLoading.value = false
                error.value = "Unable to get current location"
            }
        }
    }
    
    fun getWeatherForLocation(location: Location) {
        // ОШИБКА ПОТОКОВ: Используем viewModelScope для выполнения сетевых запросов.
        viewModelScope.launch {
            isLoading.value = true
            val result = weatherRepository.getWeatherData(location)
            
            isLoading.value = false
            result.onSuccess { data ->
                weatherData.value = data
            }.onFailure { exception ->
                error.value = exception.message ?: "Unknown error"
            }
        }
    }
    
    fun searchWeatherByCity(city: String) {
        if (city.isBlank()) {
            error.value = "City name cannot be empty"
            return
        }
        
        viewModelScope.launch {
            isLoading.value = true
            error.value = null
            
            val result = weatherRepository.getWeatherByCity(city)
            
            isLoading.value = false
            result.onSuccess { data ->
                weatherData.value = data
                cityName.value = data.cityName
                currentLocation.value = Location(0.0, 0.0, data.cityName)
            }.onFailure { exception ->
                error.value = exception.message ?: "Unknown error"
            }
        }
    }
    
    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (isActive) {
                delay(60000) // 1 минута
                currentLocation.value?.let { location ->
                    getWeatherForLocation(location)
                }
            }
        }
    }
    
    fun toggleFavorite() {
        // ОШИБКА СОСТОЯНИЯ: WeatherData иммутабельна, создаем новую копию.
        weatherData.value?.let {
            weatherData.value = it.copy(isFavorite = !it.isFavorite)
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        locationRepository.stopLocationUpdates()
        // refreshJob отменится автоматически, так как он запущен в viewModelScope.
    }
}
