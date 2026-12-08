package com.hvacpro.faultcodes.youtube.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    val youTubeApiService : YouTubeApiService = Retrofit.Builder()
        .baseUrl("https://youtube.googleapis.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(YouTubeApiService::class.java)
}