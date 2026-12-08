package com.hvacpro.faultcodes.youtube.data.model

data class Snippet(val thumbnails: ThumbnailDetails?,
                   val publishedAt:String?,
                   val channelId: String?,
                   val channelTitle: String?,
                   val title: String?,
                   val description: String?)