package com.hvacpro.faultcodes.youtube.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.data.remote.RetrofitHelper
import com.hvacpro.faultcodes.youtube.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    var nextPageToken: String? = null
    var isLoading = false
    private var isLastPage = false


    private val _uiState = MutableStateFlow<List<VideoItem>>(emptyList())
    val uiState : StateFlow<List<VideoItem>> = _uiState.asStateFlow()
    init {
        getVideo()
    }
    fun getVideo(){
        viewModelScope.launch {
            isLoading = true
            val videoResponse  = RetrofitHelper.youTubeApiService.getVideos(
                "snippet, statistics, contentDetails",
                "mostPopular",
                "VN",
                20,
                nextPageToken
                )
            nextPageToken = videoResponse.nextPageToken
            isLastPage = videoResponse.nextPageToken == null

            val ids = videoResponse.items.joinToString(",") { it.snippet.channelId }
            val channelResponse2 = RetrofitHelper.youTubeApiService.getChannels(ids,"snippet")
            val mapUrl = channelResponse2.items.associate {it.id to (it.snippet?.thumbnails?.default?.url
                ?: "") }
            videoResponse.items.forEach {
                it.channelAvatarUrl = mapUrl[it.snippet.channelId]
            }

            _uiState.update { it + videoResponse .items }
            VideoRepository.updateVideos(videoResponse.items.toMutableList())
            isLoading = false
        }
    }
    fun loadScroll(){
        if (!isLoading && !isLastPage) getVideo()
    }
}