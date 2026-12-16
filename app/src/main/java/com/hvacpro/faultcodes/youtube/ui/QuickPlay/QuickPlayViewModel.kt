package com.hvacpro.faultcodes.youtube.ui.QuickPlay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuickPlayViewModel : ViewModel(){
    private val _idVideoPlaying = MutableStateFlow<String>("")
    val idVideoPlaying : StateFlow<String> = _idVideoPlaying.asStateFlow()
    fun setIDVideo(id: String){
        viewModelScope.launch {
            _idVideoPlaying.update {  id }
        }
    }
    private val _listIDVideo = MutableStateFlow<ArrayList<String>>(ArrayList())
    val listIDVideo : StateFlow<ArrayList<String>> = _listIDVideo.asStateFlow()
    fun setListIDVideo(list: ArrayList<String>){
        viewModelScope.launch {
            _listIDVideo.update {  list }
        }
    }
    fun playPrevious(){
        val a = _listIDVideo.value.indexOf(_idVideoPlaying.value)
        if(a == 0){
            _idVideoPlaying.value = _listIDVideo.value[_listIDVideo.value.lastIndex]
        }
        else{
            _idVideoPlaying.value = _listIDVideo.value[a - 1 ]
        }
    }
    fun playNext(){
        val a = _listIDVideo.value.indexOf(_idVideoPlaying.value)
        if(a == _listIDVideo.value.lastIndex){
            _idVideoPlaying.value = _listIDVideo.value[0]
        }
        else{
            _idVideoPlaying.value = _listIDVideo.value[a + 1 ]
        }
    }
}