package com.example.zd3_2_km

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

object ImageLoader {

    private val cache = object : LruCache<String, Bitmap>(20 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount
        }
    }
    private val executor = Executors.newFixedThreadPool(4)
    private val handler = Handler(Looper.getMainLooper())

    fun load(url: String?, imageView: ImageView) {
        if (url.isNullOrEmpty() || url == "N/A") {
            imageView.setImageResource(R.drawable.poster_placeholder)
            return
        }

        val cached = cache.get(url)
        if (cached != null) {
            imageView.setImageBitmap(cached)
            return
        }

        imageView.setImageResource(R.drawable.poster_placeholder)
        imageView.tag = url
        executor.execute {
            val bitmap = try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                connection.inputStream.use { BitmapFactory.decodeStream(it) }
            } catch (e: Exception) {
                null
            }

            if (bitmap != null) {
                cache.put(url, bitmap)
            }
            handler.post {
                if (imageView.tag == url && bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                }
            }
        }
    }
}
