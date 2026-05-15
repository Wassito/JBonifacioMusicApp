package com.j.bonifacio.musicapp.data

import android.content.Context
import coil.ImageLoader
import coil.request.CachePolicy
import okhttp3.OkHttpClient

fun buildImageLoader(context: Context): ImageLoader {
    return ImageLoader.Builder(context)
        .okHttpClient {
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "Mozilla/5.0")
                        .build()
                    chain.proceed(request)
                }
                .build()
        }
        .diskCachePolicy(CachePolicy.ENABLED)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .build()
}