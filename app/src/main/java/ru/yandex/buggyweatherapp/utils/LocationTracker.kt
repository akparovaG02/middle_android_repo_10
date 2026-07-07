package ru.yandex.buggyweatherapp.utils

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.util.Log
import java.util.concurrent.CopyOnWriteArrayList

class LocationTracker private constructor(context: Context) {
    
    companion object {
        @Volatile
        private var instance: LocationTracker? = null
        
        fun getInstance(context: Context): LocationTracker {
            return instance ?: synchronized(this) {
                // УТЕЧКА ПАМЯТИ: Singleton должен использовать applicationContext.
                instance ?: LocationTracker(context.applicationContext).also { instance = it }
            }
        }
    }
    
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val listeners = CopyOnWriteArrayList<(ru.yandex.buggyweatherapp.model.Location) -> Unit>()
    
    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val newLocation = ru.yandex.buggyweatherapp.model.Location(
                latitude = location.latitude,
                longitude = location.longitude
            )
            notifyListeners(newLocation)
        }
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }
    
    fun startTracking() {
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    5000L,
                    10f,
                    locationListener
                )
            } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    5000L,
                    10f,
                    locationListener
                )
            }
        } catch (e: SecurityException) {
            Log.e("LocationTracker", "Permission denied", e)
        }
    }
    
    // УТЕЧКА РЕСУРСОВ: Добавлен метод для остановки отслеживания.
    fun stopTracking() {
        locationManager.removeUpdates(locationListener)
    }
    
    fun addListener(listener: (ru.yandex.buggyweatherapp.model.Location) -> Unit) {
        listeners.add(listener)
    }
    
    fun removeListener(listener: (ru.yandex.buggyweatherapp.model.Location) -> Unit) {
        listeners.remove(listener)
    }
    
    private fun notifyListeners(location: ru.yandex.buggyweatherapp.model.Location) {
        // Так как listeners вызываются из onLocationChanged (Main thread в данном случае), Handler не обязателен,
        // но оставим для безопасности если вызов придет с другого потока.
        for (listener in listeners) {
            listener(location)
        }
    }
}
