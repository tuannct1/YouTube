package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hvacpro.faultcodes.youtube.data.local.AppDatabase
import com.hvacpro.faultcodes.youtube.data.local.VideoRoomEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.filterNot

class QuickPlayViewModel(application: Application) : AndroidViewModel(application){
    private val _currentVideoId = MutableStateFlow("")
    val currentVideoId : StateFlow<String> = _currentVideoId.asStateFlow()
    fun setCurrentVideoId(id: String){
        viewModelScope.launch {
            _currentVideoId.update {  id }
        }
    }
    init {
        viewModelScope.launch {
            AppDatabase.getInstance(getApplication()).videoDao().getAllVideo().collect {
                _videos.value = it
            }
        }
    }
    private val _videos = MutableStateFlow<List<VideoRoomEntity>>(emptyList())
    val videos : StateFlow<List<VideoRoomEntity>> = _videos.asStateFlow()
    fun playPrevious(){
        if (_videos.value.isEmpty()) return
        val previousIndex = _videos.value.indexOfFirst { it.id == _currentVideoId.value } - 1
        if(previousIndex < 0){
            _currentVideoId.value = _videos.value.last().id
        }
        else{
            _currentVideoId.value = _videos.value[previousIndex].id
        }
    }

    fun playNext(){
        if (_videos.value.isEmpty()) return
        val nextIndex = _videos.value.indexOfFirst { it.id == _currentVideoId.value } + 1
        if(nextIndex > _videos.value.lastIndex){
            _currentVideoId.value = _videos.value[0].id
        }
        else{
            _currentVideoId.value = _videos.value[nextIndex].id
        }
    }

    fun getRelatedVideos(id: String): List<VideoRoomEntity>{
        return _videos.value.filterNot { it.id == id }
    }

    fun getCurrentVideo(): VideoRoomEntity?{
        return _videos.value.firstOrNull { it.id == _currentVideoId.value }
    }
}