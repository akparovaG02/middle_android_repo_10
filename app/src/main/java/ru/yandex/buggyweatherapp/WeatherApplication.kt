package ru.yandex.buggyweatherapp

import android.app.Application
import android.content.Context

class WeatherApplication : Application() {
    
    companion object {
        lateinit var appContext: Context
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        appContext = this
        
        // Убрал ручную инициализацию ImageLoader. 
        // Теперь мы используем Coil, который подхватывает контекст сам.
    }
}
