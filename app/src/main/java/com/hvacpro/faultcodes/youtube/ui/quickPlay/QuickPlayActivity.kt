package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.databinding.ActivityQuickPlayBinding
import com.hvacpro.faultcodes.youtube.ui.common.VideoAdapter
import com.hvacpro.faultcodes.youtube.utils.FormatUtils
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import kotlinx.coroutines.launch


class QuickPlayActivity : AppCompatActivity() {
    private lateinit var binding : ActivityQuickPlayBinding
    private lateinit var player : YouTubePlayer
    private lateinit var videoId : String
    val viewModel : QuickPlayViewModel by viewModels<QuickPlayViewModel>()
    private val headerAdapter = VideoHeaderAdapter()
    private lateinit var  videoAdapter : VideoAdapter
    private lateinit var listVideo: List<VideoItem>

    private var isShowing = true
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
            videoId = initId
            viewModel.setIDVideo(initId)
        }
        videoAdapter = VideoAdapter(viewModel.getVideos(videoId).toMutableList(),::onClick)
        binding.rvContent.adapter = ConcatAdapter(headerAdapter, videoAdapter)
        headerAdapter.submit(
            VideoHeader(viewModel.getVideoByID().snippet.title,
                viewModel.getVideoByID().channelAvatarUrl,
                FormatUtils.formatViewCount(viewModel.getVideoByID().statistics.viewCount),
                FormatUtils.formatLikeCount(viewModel.getVideoByID().statistics.likeCount),
                FormatUtils.formatPublishedAt(viewModel.getVideoByID().snippet.publishedAt),
                FormatUtils.formatCommentCount(viewModel.getVideoByID().statistics.commentCount),
                "Công Tuấn đẹp trai vãi cả chưởng")
        )

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.idVideoPlaying.collect { id ->
                        videoId = id
                    }
                }
                launch { viewModel.listVideo.collect { list->
                    listVideo = list
                } }
            }
        }

        binding.lyYoutubePlayerView.onTouchSpy = { showControls() }
        binding.lyYoutubePlayerView.onTouchSpy2 = { showControls2() }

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
                    container.isVisible  = true
                    container.alpha = 1f
                    isShowing = true
                    container.animate()
                        .alpha(0f)
                        .setStartDelay(3850)
                        .withEndAction {
                            container.isVisible  = false
                            isShowing = false
                        }
                        .setDuration(300).start()
                }
                else{
                    container.animate().cancel()
                    container.isVisible = true
                    container.alpha = 1f
                    isShowing = true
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
            val orientation = resources.configuration.orientation

            if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

            } else {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE)
    }
    fun applyOrientation(isLandscape: Boolean){
        binding.lyYoutubePlayerView.updateLayoutParams<ConstraintLayout.LayoutParams> {
            bottomToBottom = if (isLandscape) ConstraintLayout.LayoutParams.PARENT_ID
            else ConstraintLayout.LayoutParams.UNSET
        }
        binding.rvContent.isVisible = !isLandscape
        binding.main.setBackgroundColor(if (isLandscape) Color.BLACK else Color.WHITE)

        // ẩn/hiện thanh trạng thái và điều hướng
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (isLandscape) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    fun showControls(){
        if(isShowing){
            container.animate().cancel()
            container.isVisible = false
            container.alpha = 0f
            isShowing =false
        }
        else{
            container.animate().cancel()
            container.alpha = 1f
            container.isVisible  = true
            isShowing = true
            container.animate()
                .alpha(0f)
                .setStartDelay(3850)
                .withEndAction {
                    container.isVisible  = false
                    isShowing = false
                }
                .setDuration(300).start()
        }
    }
    fun showControls2(){
        container.animate().cancel()
        container.alpha = 1f
        container.isVisible  = true
        isShowing = true
        container.animate()
            .alpha(0f)
            .setStartDelay(3850)
            .withEndAction {
                container.isVisible  = false
                isShowing = false
            }
            .setDuration(300).start()
    }
    fun onClick(videoId : String){
        player.loadVideo(videoId, 0f)
        viewModel.setIDVideo(videoId)
    }
}