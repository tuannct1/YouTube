package com.hvacpro.faultcodes.youtube.data.remote

import com.hvacpro.faultcodes.youtube.data.model.ChannelResponse
import com.hvacpro.faultcodes.youtube.data.model.VideoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {
    @GET("youtube/v3/videos")
    suspend fun  getVideos(
        @Query("part") part : String,
        @Query("chart") chart : String,
        @Query("regionCode") regionCode : String,
        @Query("maxResults") maxResults : Int,
        @Query("pageToken") nextPageToken: String?
    ): VideoResponse

    @GET("youtube/v3/channels")
    suspend fun getChannels(
        @Query("id") id : String,
        @Query("part")part : String
    ): ChannelResponse
}