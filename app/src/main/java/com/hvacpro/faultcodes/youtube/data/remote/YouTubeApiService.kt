package com.hvacpro.faultcodes.youtube.data.remote

import com.google.gson.GsonBuilder
import com.hvacpro.faultcodes.youtube.data.model.VideoResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {
    @GET("youtube/v3/videos")
    suspend fun  getVideos(
        @Query("part") part : String,
        @Query("chart") chart : String,
        @Query("regionCode") regionCode : String,
        @Query("maxResults") maxResults : Int,
        @Query("key") apiKey: String
    ): VideoResponse
}