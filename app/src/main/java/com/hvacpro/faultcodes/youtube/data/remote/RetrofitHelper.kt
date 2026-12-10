package com.hvacpro.faultcodes.youtube.data.remote

import com.hvacpro.faultcodes.youtube.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitHelper {
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val old = chain.request()
            val newUrl = old.url.newBuilder()
                .addQueryParameter("key", BuildConfig.YOUTUBE_API_KEY)
                .build()
            chain.proceed(old.newBuilder().url(newUrl).build())
        }
        .build()

    val youTubeApiService: YouTubeApiService = Retrofit.Builder()
        .baseUrl("https://www.googleapis.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(YouTubeApiService::class.java)
}