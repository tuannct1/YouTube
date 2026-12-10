package com.hvacpro.faultcodes.youtube.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.data.remote.RetrofitHelper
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
            nextPageToken?.let { Log.d("abc", it) }
            val videoResponse  = RetrofitHelper.youTubeApiService.getVideos(
                "snippet, statistics, contentDetails",
                "mostPopular",
                "VN",
                10,
                nextPageToken
                )
            nextPageToken = videoResponse.nextPageToken
            isLastPage = videoResponse.nextPageToken == null
            _uiState.update { it + videoResponse .items }
            isLoading = false
        }
    }
    fun loadScroll(){
        if (!isLoading && !isLastPage) getVideo()
    }
}