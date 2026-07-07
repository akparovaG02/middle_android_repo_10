package ru.yandex.buggyweatherapp.api

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    
    companion object {
        // ОШИБКА БЕЗОПАСНОСТИ: API_KEY не должен быть захардкожен в коде. 
        // В реальном приложении он должен браться из BuildConfig или через заголовок запроса.
        const val API_KEY = "8fd9a0f2216e2bc16a09102e2af8ab1d"
        
        // ОШИБКА БЕЗОПАСНОСТИ: Использование http вместо https.
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
    }
    
    // ПРИНЦИПЫ ANDROID: Использование suspend функций для асинхронной работы с Retrofit.
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): Response<JsonObject>
    
    @GET("weather")
    suspend fun getWeatherByCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): Response<JsonObject>
    
    @GET("forecast")
    suspend fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): Response<JsonObject>
}
