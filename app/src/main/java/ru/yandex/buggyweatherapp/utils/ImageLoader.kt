package ru.yandex.buggyweatherapp.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.widget.ImageView
import kotlinx.coroutines.*
import java.net.URL

object ImageLoader {
    
    // ПАМЯТЬ: Используем LruCache вместо обычного HashMap для предотвращения OOM (Out Of Memory).
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = maxMemory / 8
    private val imageCache = object : LruCache<String, Bitmap>(cacheSize) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return bitmap.byteCount / 1024
        }
    }
    
    // УТЕЧКА ПАМЯТИ: Удален viewReferences HashMap, который удерживал ссылки на ImageView и вызывал утечки Activity.
    
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    suspend fun loadImage(url: String): Bitmap? = withContext(Dispatchers.IO) {
        imageCache.get(url)?.let { return@withContext it }
        
        try {
            val connection = URL(url).openConnection()
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            val inputStream = connection.getInputStream()
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            
            if (bitmap != null) {
                imageCache.put(url, bitmap)
            }
            bitmap
        } catch (e: Exception) {
            null
        }
    }
    
    fun loadInto(url: String, imageView: ImageView) {
        val cached = imageCache.get(url)
        if (cached != null) {
            imageView.setImageBitmap(cached)
            return
        }
        
        // ПОТОКИ: Используем CoroutineScope вместо создания новых неконтролируемых Thread.
        scope.launch {
            val bitmap = loadImage(url)
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap)
            }
        }
    }
}
