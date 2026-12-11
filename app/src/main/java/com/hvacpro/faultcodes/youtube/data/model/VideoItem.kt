package com.hvacpro.faultcodes.youtube.data.model

data class VideoItem(val snippet: Snippet,
                     val contentDetails: ContentDetails,
                     val statistics: Statistics,
                     var channelAvatarUrl: String?,
                     val id : String)