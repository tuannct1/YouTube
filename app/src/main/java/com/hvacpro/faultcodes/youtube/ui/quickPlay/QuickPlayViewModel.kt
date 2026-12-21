package com.hvacpro.faultcodes.youtube.ui.quickPlay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.filterNot

class QuickPlayViewModel : ViewModel(){
    private val _currentVideoId = MutableStateFlow<String>("")
    val currentVideoId : StateFlow<String> = _currentVideoId.asStateFlow()
    fun setCurrentVideoId(id: String){
        viewModelScope.launch {
            _currentVideoId.update {  id }
        }
    }
    private val _videos = MutableStateFlow<List<VideoItem>>(VideoRepository.listVideo)
    val videos : StateFlow<List<VideoItem>> = _videos.asStateFlow()
    fun playPrevious(){
        val previousIndex = _videos.value.indexOfFirst  { it.id == _currentVideoId.value} - 1
        if(previousIndex == -1){
            _currentVideoId.value = _videos.value.last().id
        }
        else{
            _currentVideoId.value = _videos.value[previousIndex].id
        }
    }
    fun playNext(){
        val nextIndex = _videos.value.indexOfFirst  { it.id == _currentVideoId.value} + 1
        if(nextIndex > _videos.value.lastIndex){
            _currentVideoId.value = _videos.value[0].id
        }
        else{
            _currentVideoId.value = _videos.value[nextIndex].id
        }
    }
    fun getRelatedVideos(id : String): List<VideoItem>{
        return VideoRepository.listVideo.filterNot { it.id == id }
    }
    fun getCurrentVideo(): VideoItem{
        return VideoRepository.listVideo.first   { it.id == _currentVideoId.value }
    }
}