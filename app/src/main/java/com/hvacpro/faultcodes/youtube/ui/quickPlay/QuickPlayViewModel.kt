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
    private val _idVideoPlaying = MutableStateFlow<String>("")
    val idVideoPlaying : StateFlow<String> = _idVideoPlaying.asStateFlow()
    fun setIDVideo(id: String){
        viewModelScope.launch {
            _idVideoPlaying.update {  id }
        }
    }
    private val _listVideo = MutableStateFlow<List<VideoItem>>(VideoRepository.listVideo)
    val listVideo : StateFlow<List<VideoItem>> = _listVideo.asStateFlow()
    fun playPrevious(){
        val a = _listVideo.value.indexOfFirst  { it.id == _idVideoPlaying.value} - 1
        if(a == -1){
            _idVideoPlaying.value = _listVideo.value.last().id
        }
        else{
            _idVideoPlaying.value = _listVideo.value[a].id
        }
    }
    fun playNext(){
        val a = _listVideo.value.indexOfFirst  { it.id == _idVideoPlaying.value} + 1
        if(a > _listVideo.value.lastIndex){
            _idVideoPlaying.value = _listVideo.value[0].id
        }
        else{
            _idVideoPlaying.value = _listVideo.value[a].id
        }
    }
    fun getVideos(id : String): List<VideoItem>{
        return VideoRepository.listVideo.filterNot { it.id == id }
    }
    fun getVideoByID(): VideoItem{
        return VideoRepository.listVideo.first   { it.id == _idVideoPlaying.value }
    }
}