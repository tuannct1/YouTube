package com.hvacpro.faultcodes.youtube.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video")
data class VideoRoomEntity(
    @PrimaryKey
    val id: String,
    val channelAvatarUrl: String = "",
    val publishedAt: String = "",
    val channelId: String = "",
    val channelTitle: String = "",
    val title: String = "",
    val description: String = "",
    val duration: String = "",
    val viewCount: String = "",
    val likeCount: String = "",
    val dislikeCount: String = "",
    val favoriteCount: String = "",
    val commentCount: String = "",
    val url: String = ""
)