package com.hvacpro.faultcodes.youtube.ui

import com.hvacpro.faultcodes.youtube.data.model.VideoItem

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val videos: List<VideoItem>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}