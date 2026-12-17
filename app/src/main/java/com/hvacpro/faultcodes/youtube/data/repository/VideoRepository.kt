package com.hvacpro.faultcodes.youtube.data.repository

import com.hvacpro.faultcodes.youtube.data.model.VideoItem

object VideoRepository {
    var listVideo = mutableListOf<VideoItem>()
    private lateinit var videoItem : VideoItem
    fun updateVideos(list: MutableList<VideoItem>){
        listVideo += list
    }
    fun getVideos(id : String): List<VideoItem>{
        return listVideo.filterNot { it.id == id }
    }
}