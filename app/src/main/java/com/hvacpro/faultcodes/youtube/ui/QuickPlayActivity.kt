package com.hvacpro.faultcodes.youtube.ui

import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.databinding.ActivityQuickPlayBinding
import com.hvacpro.faultcodes.youtube.databinding.ViewPlayerControlsBinding
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener


class QuickPlayActivity : AppCompatActivity() {
    private lateinit var binding : ActivityQuickPlayBinding
    private lateinit var player : YouTubePlayer

    private lateinit var container : View
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityQuickPlayBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val videoId = intent.getStringExtra("videoId") ?: ""

        binding.lyYoutubePlayerView.onTouchSpy = { showControls() }

        lifecycle.addObserver(binding.youtubePlayerView)

        val customUi = binding.youtubePlayerView.inflateCustomPlayerUi(R.layout.view_player_controls)
        container = customUi.findViewById(R.id.controlsContainer)

        binding.youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener(){
            override fun onReady(youTubePlayer: YouTubePlayer) {
                player = youTubePlayer
                youTubePlayer.loadVideo(videoId, 0f)
            }
            override fun onStateChange(
                youTubePlayer: YouTubePlayer,
                state: PlayerConstants.PlayerState
            ) {
                if (state == PlayerConstants.PlayerState.PLAYING) {
                    container.visibility = View.VISIBLE
                    container.animate().alpha(0f).setStartDelay(3850).withEndAction { container.visibility =
                        View.GONE }.setDuration(300).start()
                }
            }
        })
    }
    fun showControls(){
        container.animate().cancel()
        container.alpha = 1f
        container.visibility = View.VISIBLE
        container.animate().alpha(0f).setStartDelay(3800).withEndAction { container.visibility =
            View.GONE }.setDuration(300).start()
    }

}