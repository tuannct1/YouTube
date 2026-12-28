package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.motion.widget.MotionLayout
import androidx.constraintlayout.motion.widget.TransitionAdapter
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.databinding.FragmentQuickPlayBinding
import com.hvacpro.faultcodes.youtube.ui.common.VideoAdapter
import com.hvacpro.faultcodes.youtube.utils.FormatUtils
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.views.YouTubePlayerSeekBarListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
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

    private var isPlaying = false
    private var currentSecond = 0f
    private var areControlsVisible = false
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

        videoId = viewModel.currentVideoId.value
        videoAdapter = VideoAdapter(viewModel.getRelatedVideos(videoId).toMutableList(), ::onVideoSelected)
        binding.rvContent.adapter = ConcatAdapter(headerAdapter, videoAdapter)
        updateVideoInfo(videoId)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentVideoId.collect { id ->
                        if (id.isNotEmpty() && id != videoId) {
                            videoId = id
                            updateVideoInfo(id)
                            if (::youTubePlayer.isInitialized) {
                                youTubePlayer.loadVideo(id, 0f)
                            }
                        }
                    }
                }
                launch {
                    viewModel.videos.collect { list ->
                        listVideo = list
                    }
                }
            }
        }

        container = binding.playerControls.root
        setupPlayer()
        setupControls()
        setupPlayerGestures()

        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            applyOrientation(true)
        }
    }

    private fun updateVideoInfo(id: String) {
        val currentVideo = viewModel.getCurrentVideo()
        headerAdapter.submit(
            VideoHeader(
                currentVideo.snippet.title,
                currentVideo.channelAvatarUrl,
                FormatUtils.formatViewCount(currentVideo.statistics.viewCount),
                FormatUtils.formatLikeCount(currentVideo.statistics.likeCount),
                FormatUtils.formatPublishedAt(currentVideo.snippet.publishedAt),
                FormatUtils.formatCommentCount(currentVideo.statistics.commentCount),
                "Công Tuấn đẹp trai vãi cả chưởng"
            )
        )
        videoAdapter.replaceList(viewModel.getRelatedVideos(id))
    }

    private fun setupPlayer() {
        viewLifecycleOwner.lifecycle.addObserver(binding.youtubePlayerView)

        val options = IFramePlayerOptions.Builder(requireContext())
            .controls(0)
            .rel(0)
            .build()

        binding.youtubePlayerView.initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                this@QuickPlayFragment.youTubePlayer = youTubePlayer
                youTubePlayer.addListener(binding.playerControls.youtubePlayerSeekBar)
                binding.playerControls.youtubePlayerSeekBar.youtubePlayerSeekBarListener =
                    object : YouTubePlayerSeekBarListener {
                        override fun seekTo(time: Float) {
                            youTubePlayer.seekTo(time)
                            showControlsWithAutoHide()
                        }
                    }
                youTubePlayer.loadVideo(videoId, 0f)
            }

            override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                currentSecond = second
            }

            override fun onStateChange(
                youTubePlayer: YouTubePlayer,
                state: PlayerConstants.PlayerState
            ) {
                if (state == PlayerConstants.PlayerState.PLAYING) {
                    isPlaying = true
                    binding.playerControls.imgPlayPause.setImageResource(R.drawable.ic_pause)
                    if (areControlsVisible) {
                        showControlsWithAutoHide()
                    }
                } else if (state == PlayerConstants.PlayerState.PAUSED ||
                    state == PlayerConstants.PlayerState.ENDED
                ) {
                    isPlaying = false
                    binding.playerControls.imgPlayPause.setImageResource(R.drawable.ic_play)
                    showControlsKeepVisible()
                }
            }
        }, options)
    }

    private fun setupControls() {
        binding.playerControls.imgPlayPause.setOnClickListener {
            if (!::youTubePlayer.isInitialized) return@setOnClickListener
            if (isPlaying) {
                youTubePlayer.pause()
            } else {
                youTubePlayer.play()
            }
        }

        binding.playerControls.imgNext.setOnClickListener {
            viewModel.playNext()
            showControlsWithAutoHide()
        }

        binding.playerControls.imgPrevious.setOnClickListener {
            viewModel.playPrevious()
            showControlsWithAutoHide()
        }

        binding.playerControls.imgFullscreen.setOnClickListener {
            val orientation = resources.configuration.orientation
            if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupPlayerGestures() {
        val playerRect = Rect()
        var isTouchInPlayer = false

        val gestureDetector = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    if (binding.main.progress > 0.5f) {
                        binding.main.transitionToStart()
                    } else {
                        toggleControls()
                    }
                    return true
                }

                override fun onDoubleTap(e: MotionEvent): Boolean {
                    if (binding.main.progress > 0.5f || !::youTubePlayer.isInitialized) {
                        return false
                    }
                    val isRightHalf = e.x > (playerRect.left + playerRect.width() / 2f)
                    val targetSecond = if (isRightHalf) {
                        currentSecond + 10f
                    } else {
                        (currentSecond - 10f).coerceAtLeast(0f)
                    }
                    youTubePlayer.seekTo(targetSecond)
                    hideControls()
                    return true
                }
            }
        )

        binding.main.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                binding.lyYoutubePlayerView.getHitRect(playerRect)
                isTouchInPlayer = playerRect.contains(event.x.toInt(), event.y.toInt())
            }
            if (isTouchInPlayer) {
                gestureDetector.onTouchEvent(event)
            }
            val consumeInLandscape = isTouchInPlayer &&
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            if (event.actionMasked == MotionEvent.ACTION_UP ||
                event.actionMasked == MotionEvent.ACTION_CANCEL
            ) {
                isTouchInPlayer = false
            }
            consumeInLandscape
        }

        binding.main.setTransitionListener(object : TransitionAdapter() {
            override fun onTransitionChange(
                motionLayout: MotionLayout?,
                startId: Int,
                endId: Int,
                progress: Float
            ) {
                if (progress > 0.05f && areControlsVisible) {
                    hideControls()
                }
            }
        })
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE)
    }

    fun applyOrientation(isLandscape: Boolean) {
        binding.main.enableTransition(R.id.transition_minimize, !isLandscape)
        val startSet = binding.main.getConstraintSet(R.id.start)
        if (startSet != null) {
            if (isLandscape) {
                startSet.connect(
                    R.id.ly_youtube_player_view,
                    ConstraintSet.BOTTOM,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.BOTTOM
                )
                startSet.setDimensionRatio(R.id.ly_youtube_player_view, null)
                startSet.setVisibility(R.id.rv_content, View.GONE)
            } else {
                startSet.clear(R.id.ly_youtube_player_view, ConstraintSet.BOTTOM)
                startSet.setDimensionRatio(R.id.ly_youtube_player_view, "16:9")
                startSet.setVisibility(R.id.rv_content, View.VISIBLE)
            }
            binding.main.updateState(R.id.start, startSet)
            binding.main.requestLayout()
        }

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
            hideControls()
        } else if (isPlaying) {
            showControlsWithAutoHide()
        } else {
            showControlsKeepVisible()
        }
    }

    fun hideControls() {
        container.animate().cancel()
        container.isVisible = false
        container.alpha = 0f
        areControlsVisible = false
    }

    fun showControlsKeepVisible() {
        container.animate().cancel()
        container.isVisible = true
        container.alpha = 1f
        areControlsVisible = true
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
            .setDuration(300)
            .start()
    }

    fun onVideoSelected(videoId: String) {
        viewModel.setCurrentVideoId(videoId)
    }

    override fun onDestroyView() {
        if (::container.isInitialized) {
            container.animate().cancel()
        }
        if (isRemoving) {
            val window = requireActivity().window
            WindowCompat.getInsetsController(window, window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
            requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            viewModel.setCurrentVideoId("")
        }
        super.onDestroyView()
        _binding = null
    }
}
