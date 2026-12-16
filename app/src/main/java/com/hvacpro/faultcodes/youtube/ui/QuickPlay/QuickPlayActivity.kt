package com.hvacpro.faultcodes.youtube.ui.QuickPlay

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.databinding.ActivityQuickPlayBinding
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import kotlinx.coroutines.launch


class QuickPlayActivity : AppCompatActivity() {
    private lateinit var binding : ActivityQuickPlayBinding
    private lateinit var player : YouTubePlayer
    private lateinit var videoId : String
    val viewModel : QuickPlayViewModel by viewModels<QuickPlayViewModel>()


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
        if (savedInstanceState == null) {
            val initId = intent.getStringExtra("videoId") ?: ""
            val initIds = intent.getStringArrayListExtra("videoIds") ?: ArrayList()
            viewModel.setIDVideo(initId)
            viewModel.setListIDVideo(initIds)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.idVideoPlaying.collect { id ->
                        videoId = id
                    }
                }
            }
        }

        binding.lyYoutubePlayerView.onTouchSpy = { showControls() }

        lifecycle.addObserver(binding.youtubePlayerView)

        val customUi = binding.youtubePlayerView.inflateCustomPlayerUi(R.layout.view_player_controls)
        container = customUi.findViewById(R.id.controlsContainer)

        binding.youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener(){
            override fun onReady(youTubePlayer: YouTubePlayer) {
                player = youTubePlayer
//                val currentId = viewModel.idVideoPlaying.value
//                youTubePlayer.loadVideo(currentId, 0f)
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
        customUi.findViewById<View>(R.id.imgNext).setOnClickListener {
            viewModel.playNext()
            player.loadVideo(videoId, 0f)

        }
        customUi.findViewById<View>(R.id.imgPrevious).setOnClickListener {
            viewModel.playPrevious()
            player.loadVideo(videoId, 0f)

        }
        customUi.findViewById<View>(R.id.imgFullscreen).setOnClickListener {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
            binding.youtubePlayerView.updateLayoutParams {
                height = ViewGroup.LayoutParams.MATCH_PARENT
                width = ViewGroup.LayoutParams.WRAP_CONTENT
            }
            binding.lyYoutubePlayerView.updateLayoutParams {
                height = ViewGroup.LayoutParams.MATCH_PARENT
                width = ViewGroup.LayoutParams.WRAP_CONTENT
            }
        }
    }
    fun showControls(){
        container.animate().cancel()
        container.alpha = 1f
        container.visibility = View.VISIBLE
        container.animate().alpha(0f).setStartDelay(3800).withEndAction { container.visibility =
            View.GONE }.setDuration(300).start()
    }

}