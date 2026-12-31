package com.hvacpro.faultcodes.youtube.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hvacpro.faultcodes.youtube.data.local.AppDatabase
import com.hvacpro.faultcodes.youtube.data.local.VideoRoomEntity
import com.hvacpro.faultcodes.youtube.data.remote.RetrofitHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    var nextPageToken: String? = null
    private var isLastPage = false

    private val _uiState = MutableStateFlow<List<VideoRoomEntity>>(emptyList())
    val uiState : StateFlow<List<VideoRoomEntity>> = _uiState.asStateFlow()
    private val _isLoading = MutableStateFlow<Boolean>(false)
    val isLoading : MutableStateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            AppDatabase.getInstance(getApplication()).videoDao().getAllVideo().collect {
                _uiState.value = it
            }
        }
        getVideo()
    }
    fun getVideo(){
        viewModelScope.launch {
            isLoading.value = true
            val videoResponse  = RetrofitHelper.youTubeApiService.getVideos(
                "snippet, statistics, contentDetails",
                "mostPopular",
                "VN",
                5,
                nextPageToken
                )
            isLastPage = videoResponse.nextPageToken == null

            val ids = videoResponse.items.joinToString(",") { it.snippet.channelId }
            val channelResponse2 = RetrofitHelper.youTubeApiService.getChannels(ids,"snippet")

            val mapUrl = channelResponse2.items.associate {it.id to (it.snippet?.thumbnails?.default?.url
                ?: "") }

            videoResponse.items.forEach {
                it.channelAvatarUrl = mapUrl[it.snippet.channelId]
            }
            delay(1000.milliseconds)

            val roomVideos = videoResponse.items.map {
                VideoRoomEntity(
                    it.id,
                    it.channelAvatarUrl.orEmpty(),
                    it.snippet.publishedAt.orEmpty(),
                    it.snippet.channelId,
                    it.snippet.channelTitle.orEmpty(),
                    it.snippet.title.orEmpty(),
                    it.snippet.description.orEmpty(),
                    it.contentDetails.duration.orEmpty(),
                    it.statistics.viewCount.orEmpty(),
                    it.statistics.likeCount.orEmpty(),
                    it.statistics.dislikeCount.orEmpty(),
                    it.statistics.favoriteCount.orEmpty(),
                    it.statistics.commentCount.orEmpty(),
                    it.snippet.thumbnails?.medium?.url
                        ?: it.snippet.thumbnails?.high?.url
                        ?: it.snippet.thumbnails?.default?.url
                        ?: ""
                )
            }
            if(nextPageToken == null){
                AppDatabase.getInstance(getApplication()).videoDao().replaceAll(roomVideos)
            }
            else{
                AppDatabase.getInstance(getApplication()).videoDao().createVideos(roomVideos)
            }
            nextPageToken = videoResponse.nextPageToken
            isLoading.value = false
        }
    }
    fun loadScroll(){
        if (!isLoading.value && !isLastPage) getVideo()
    }
}