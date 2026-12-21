package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.databinding.FragmentQuickPlayBinding
import com.hvacpro.faultcodes.youtube.ui.common.VideoAdapter
import com.hvacpro.faultcodes.youtube.utils.FormatUtils
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import kotlinx.coroutines.launch

class QuickPlayFragment : Fragment() {
    private var _binding: FragmentQuickPlayBinding? = null
    private val binding get() = _binding!!

    private lateinit var youTubePlayer: YouTubePlayer
    private lateinit var videoId: String
    val viewModel: QuickPlayViewModel by activityViewModels()
    private val headerAdapter = VideoHeaderAdapter()
    private lateinit var videoAdapter: VideoAdapter
    private lateinit var listVideo: List<VideoItem>
    var isDoubleTapPending = false

    private var areControlsVisible = true
    private lateinit var container: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuickPlayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        videoId = viewModel.currentVideoId.value
        videoAdapter = VideoAdapter(viewModel.getRelatedVideos(videoId).toMutableList(), ::onVideoSelected)
        binding.rvContent.adapter = ConcatAdapter(headerAdapter, videoAdapter)
        headerAdapter.submit(
            VideoHeader(
                viewModel.getCurrentVideo().snippet.title,
                viewModel.getCurrentVideo().channelAvatarUrl,
                FormatUtils.formatViewCount(viewModel.getCurrentVideo().statistics.viewCount),
                FormatUtils.formatLikeCount(viewModel.getCurrentVideo().statistics.likeCount),
                FormatUtils.formatPublishedAt(viewModel.getCurrentVideo().snippet.publishedAt),
                FormatUtils.formatCommentCount(viewModel.getCurrentVideo().statistics.commentCount),
                "Công Tuấn đẹp trai vãi cả chưởng"
            )
        )

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentVideoId.collect { id ->
                        videoId = id
                    }
                }
                launch {
                    viewModel.videos.collect { list ->
                        listVideo = list
                    }
                }
            }
        }

        binding.lyYoutubePlayerView.onCenterTap = { toggleControls() }
        binding.lyYoutubePlayerView.onEdgeTap = { showControlsWithAutoHide() }
        binding.lyYoutubePlayerView.onDoubleTap = { onDoubleTapped() }

        viewLifecycleOwner.lifecycle.addObserver(binding.youtubePlayerView)

        val customUi = binding.youtubePlayerView.inflateCustomPlayerUi(R.layout.view_player_controls)
        container = customUi.findViewById(R.id.controlsContainer)

        binding.youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                this@QuickPlayFragment.youTubePlayer = youTubePlayer
                youTubePlayer.loadVideo(videoId, 0f)
            }

            override fun onStateChange(
                youTubePlayer: YouTubePlayer,
                state: PlayerConstants.PlayerState
            ) {
                if (state == PlayerConstants.PlayerState.PLAYING) {
                    if (!isDoubleTapPending) {
                        container.isVisible = true
                        container.alpha = 1f
                        areControlsVisible = true
                        container.animate()
                            .alpha(0f)
                            .setStartDelay(3850)
                            .withEndAction {
                                container.isVisible = false
                                areControlsVisible = false
                            }
                            .setDuration(300).start()
                    }
                    isDoubleTapPending = false
                } else if (state == PlayerConstants.PlayerState.PAUSED) {
                    if (!isDoubleTapPending) {
                        container.animate().cancel()
                        container.isVisible = true
                        container.alpha = 1f
                        areControlsVisible = true
                    }
                }
            }
        })

        customUi.findViewById<View>(R.id.imgNext).setOnClickListener {
            viewModel.playNext()
            youTubePlayer.loadVideo(videoId, 0f)
        }
        customUi.findViewById<View>(R.id.imgPrevious).setOnClickListener {
            viewModel.playPrevious()
            youTubePlayer.loadVideo(videoId, 0f)
        }
        customUi.findViewById<View>(R.id.imgFullscreen).setOnClickListener {
            val orientation = resources.configuration.orientation
            if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE)
    }

    fun applyOrientation(isLandscape: Boolean) {
        binding.lyYoutubePlayerView.updateLayoutParams<ConstraintLayout.LayoutParams> {
            bottomToBottom = if (isLandscape) ConstraintLayout.LayoutParams.PARENT_ID
            else ConstraintLayout.LayoutParams.UNSET
        }
        binding.rvContent.isVisible = !isLandscape
        binding.main.setBackgroundColor(if (isLandscape) Color.BLACK else Color.WHITE)

        val window = requireActivity().window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (isLandscape) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    fun toggleControls() {
        if (areControlsVisible) {
            container.animate().cancel()
            container.isVisible = false
            container.alpha = 0f
            areControlsVisible = false
        } else {
            container.animate().cancel()
            container.alpha = 1f
            container.isVisible = true
            areControlsVisible = true
            container.animate()
                .alpha(0f)
                .setStartDelay(3850)
                .withEndAction {
                    container.isVisible = false
                    areControlsVisible = false
                }
                .setDuration(300).start()
        }
    }

    fun showControlsWithAutoHide() {
        container.animate().cancel()
        container.alpha = 1f
        container.isVisible = true
        areControlsVisible = true
        container.animate()
            .alpha(0f)
            .setStartDelay(3850)
            .withEndAction {
                container.isVisible = false
                areControlsVisible = false
            }
            .setDuration(300).start()
    }

    fun onVideoSelected(videoId: String) {
        youTubePlayer.loadVideo(videoId, 0f)
        viewModel.setCurrentVideoId(videoId)
    }

    fun onDoubleTapped() {
        isDoubleTapPending = true
        container.isVisible = false
        areControlsVisible = false
    }

    override fun onDestroyView() {
        if (::container.isInitialized) {
            container.animate().cancel()
        }
        super.onDestroyView()
        _binding = null
    }
}