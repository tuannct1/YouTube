package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Outline
import android.graphics.Rect
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import kotlin.math.abs
import androidx.constraintlayout.motion.widget.MotionLayout
import androidx.constraintlayout.motion.widget.TransitionAdapter
import androidx.constraintlayout.widget.ConstraintSet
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
    private var stashedOnLeft = false
    private var stashedY = 0f
    private var isExtraMiniPlayer = false
    private var isExpandingFromMini = false
    private var expandStartTransX = 0f
    private var expandStartTransY = 0f
    private var expandStartVisualW = 0f
    private var expandStartAlpha = 1f
    private var playerCornerRadius = 0f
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
                            if (binding.main.isMinimized()) {
                                expandMiniPlayer()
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
        setupPlayerRoundedCorners()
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

        val options = IFramePlayerOptions.Builder(requireContext())
            .controls(0)
            .rel(0)
            .build()

        binding.youtubePlayerView.initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                this@QuickPlayFragment.youTubePlayer = youTubePlayer

                //add seekbar của thư viện có sẵn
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
                    binding.miniPlayerControls.imgMiniPlayPause.setImageResource(R.drawable.ic_pause)
                    if (areControlsVisible && !binding.main.isMinimized() && binding.main.progress <= 0.5f) {
                        showControlsWithAutoHide()
                    }
                } else if (state == PlayerConstants.PlayerState.PAUSED ||
                    state == PlayerConstants.PlayerState.ENDED
                ) {
                    isPlaying = false
                    binding.playerControls.imgPlayPause.setImageResource(R.drawable.ic_play)
                    binding.miniPlayerControls.imgMiniPlayPause.setImageResource(R.drawable.ic_play)
                    if (!binding.main.isMinimized() && binding.main.progress <= 0.5f) {
                        showControlsKeepVisible()
                    }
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

        binding.miniPlayerControls.imgMiniPlayPause.setOnClickListener {
            if (!::youTubePlayer.isInitialized) return@setOnClickListener
            if (isPlaying) {
                youTubePlayer.pause()
            } else {
                youTubePlayer.play()
            }
        }

        binding.miniPlayerControls.imgMiniClose.setOnClickListener {
            if (::youTubePlayer.isInitialized) {
                youTubePlayer.pause()
            }
            parentFragmentManager.popBackStack()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupPlayerGestures() {
        val playerRect = Rect()
        val touchSlop = ViewConfiguration.get(requireContext()).scaledTouchSlop
        var isTouchInPlayer = false
        var isTouchInMiniPlayer = false
        var isDraggingMiniPlayer = false
        var downRawX = 0f
        var downRawY = 0f
        var lastRawX = 0f
        var lastRawY = 0f

        val gestureDetector = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    if (binding.main.isMinimized()) {
                        expandMiniPlayer()
                    } else {
                        toggleControls()
                    }
                    return true
                }

                override fun onDoubleTap(e: MotionEvent): Boolean {
                    if (binding.main.isMinimized()) {
                        isDraggingMiniPlayer = false
                        toggleExtraMiniPlayer()
                        return true
                    }
                    if (!::youTubePlayer.isInitialized) return false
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

        binding.btnRestoreMiniPlayer.setOnClickListener {
            restoreMiniPlayer()
        }

        binding.main.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {

                    //Lấy vùng chạm chủa playerview
                    binding.lyYoutubePlayerView.getHitRect(playerRect)

                    //Kiểm tra có chạm vào trúng vùng playerview không
                    isTouchInPlayer = playerRect.contains(event.x.toInt(), event.y.toInt())

                    //Kiểm tra xem cứ chạm có chạm vào mini player không
                    isTouchInMiniPlayer = isTouchInPlayer && binding.main.isMinimized()
                    //Set trạng thái kéo là false
                    isDraggingMiniPlayer = false

                    downRawX = event.rawX
                    downRawY = event.rawY
                    lastRawX = event.rawX
                    lastRawY = event.rawY
                }

                MotionEvent.ACTION_MOVE -> {
                    //Kiểm tra xem điểm chạm đầu có phải là miniplayer không nếu không phải thì bỏ qua để motionlayout tự xử
                    if (isTouchInMiniPlayer) {
                        if (!isDraggingMiniPlayer &&
                            (abs(event.rawX - downRawX) > touchSlop || abs(event.rawY - downRawY) > touchSlop)
                        ) {
                            isDraggingMiniPlayer = true
                        }

                        //Di chuyển miniplayer theo ngón tay
                        if (isDraggingMiniPlayer) {
                            binding.lyYoutubePlayerView.translationX += event.rawX - lastRawX
                            binding.lyYoutubePlayerView.translationY += event.rawY - lastRawY
                        }

                        //Cập nhật toạ độ
                        lastRawX = event.rawX
                        lastRawY = event.rawY
                    }
                }
            }

            if (isTouchInPlayer) {
                gestureDetector.onTouchEvent(event)
            }

            val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val consumeEvent = (isTouchInPlayer && isLandscape) || isTouchInMiniPlayer

            if (event.actionMasked == MotionEvent.ACTION_UP ||
                event.actionMasked == MotionEvent.ACTION_CANCEL
            ) {
                if (isDraggingMiniPlayer && isTouchInMiniPlayer) {
                    snapOrStashMiniPlayer()
                }
                isTouchInPlayer = false
                isTouchInMiniPlayer = false
                isDraggingMiniPlayer = false
            }
            consumeEvent
        }

        binding.main.setTransitionListener(object : TransitionAdapter() {
            override fun onTransitionChange(
                motionLayout: MotionLayout?,
                startId: Int,
                endId: Int,
                progress: Float
            ) {
                updateMiniPlayerStyle(progress)
                if (startId == R.id.start && endId == R.id.end && progress > 0.05f && areControlsVisible) {
                    hideControls()
                }
                if (isExpandingFromMini) {
                    val player = binding.lyYoutubePlayerView
                    player.translationX = expandStartTransX * progress
                    player.translationY = expandStartTransY * progress
                    player.alpha = 1f - (1f - expandStartAlpha) * progress
                    val fullW = binding.main.width.toFloat()
                    if (player.width > 0 && fullW > 0f) {
                        val targetW = fullW + (expandStartVisualW - fullW) * progress
                        val scale = targetW / player.width
                        player.scaleX = scale
                        player.scaleY = scale
                    }
                    binding.miniPlayerControls.root.isVisible = false
                    binding.miniPlayerControls.root.alpha = 0f
                } else if (progress > 0.8f) {
                    binding.miniPlayerControls.root.isVisible = true
                    binding.miniPlayerControls.root.alpha = ((progress - 0.8f) / 0.2f).coerceIn(0f, 1f)
                } else {
                    binding.miniPlayerControls.root.isVisible = false
                    binding.miniPlayerControls.root.alpha = 0f
                }
            }

            override fun onTransitionCompleted(motionLayout: MotionLayout?, currentId: Int) {
                if (currentId == R.id.start && isExpandingFromMini) {
                    val player = binding.lyYoutubePlayerView
                    player.translationX = 0f
                    player.translationY = 0f
                    player.scaleX = 1f
                    player.scaleY = 1f
                    player.alpha = 1f
                }
                isExpandingFromMini = false
                val isMini = currentId == R.id.end
                updateMiniPlayerStyle(if (isMini) 1f else 0f)
                binding.miniPlayerControls.root.isVisible = isMini
                binding.miniPlayerControls.root.alpha = if (isMini) 1f else 0f
                if (isMini) {
                    hideControls()
                    motionLayout?.enableTransition(R.id.transition_minimize, false)
                }
            }
        })
    }

    private fun setupPlayerRoundedCorners() {
        binding.lyYoutubePlayerView.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, playerCornerRadius)
            }
        }
        binding.lyYoutubePlayerView.clipToOutline = true
    }

    private fun updateMiniPlayerStyle(progress: Float) {
        val density = resources.displayMetrics.density
        playerCornerRadius = 12f * density * progress
        binding.lyYoutubePlayerView.elevation = 8f * density * progress
        binding.lyYoutubePlayerView.invalidateOutline()
    }

    private fun toggleExtraMiniPlayer() {
        isExtraMiniPlayer = !isExtraMiniPlayer
        val player = binding.lyYoutubePlayerView
        val parentW = binding.main.width.toFloat()
        val parentH = binding.main.height.toFloat()
        val density = resources.displayMetrics.density

        val scale = if (isExtraMiniPlayer) 1.8f else 1f
        val extraH = (player.height * scale - player.height) / 2f
        val marginL = 12f * density
        val top = 40f * density + extraH
        val bottom = (parentH - player.height - 62f * density - extraH).coerceAtLeast(top)

        val targetX = if (isExtraMiniPlayer) {
            (parentW - player.width) / 2f
        } else if (player.x + player.width / 2f < parentW / 2f) {
            marginL
        } else {
            parentW - player.width - marginL
        }
        val targetY = if (player.y + player.height / 2f < parentH / 2f) top else bottom

        player.animate()
            .scaleX(scale)
            .scaleY(scale)
            .x(targetX)
            .y(targetY)
            .setDuration(220)
            .start()
    }

    private fun snapOrStashMiniPlayer() {
        val player = binding.lyYoutubePlayerView
        val parentW = binding.main.width.toFloat()
        val parentH = binding.main.height.toFloat()
        val density = resources.displayMetrics.density

        val scale = if (isExtraMiniPlayer) 1.8f else 1f
        val scaledW = player.width * scale
        val extraW = (scaledW - player.width) / 2f
        val extraH = (player.height * scale - player.height) / 2f

        val marginL = 12f * density
        val top = 40f * density + extraH
        val bottom = (parentH - player.height - 62f * density - extraH).coerceAtLeast(top)
        val safeY = player.y.coerceIn(40f * density, (parentH - player.height - 62f * density).coerceAtLeast(40f * density))

        val visualLeft = player.x - extraW
        val visualRight = visualLeft + scaledW

        when {
            //Kiểm tra vị trí của player để ẩn
            visualLeft < -scaledW * 0.35f -> stashMiniPlayer(true, safeY)
            visualRight > parentW + scaledW * 0.35f -> stashMiniPlayer(false, safeY)

            //Nếu không bị ẩn thì đẩy về giữa (nếu đang phóng to) hoặc 4 góc
            else -> {
                val targetX = if (isExtraMiniPlayer) {
                    (parentW - player.width) / 2f
                } else if (player.x + player.width / 2f < parentW / 2f) {
                    marginL
                } else {
                    parentW - player.width - marginL
                }
                val targetY = if (player.y + player.height / 2f < parentH / 2f) top else bottom
                player.animate()
                    .x(targetX)
                    .y(targetY)
                    .setDuration(220)
                    .start()
            }
        }
    }

    private fun stashMiniPlayer(onLeft: Boolean, targetY: Float) {
        val player = binding.lyYoutubePlayerView
        val btnRestore = binding.btnRestoreMiniPlayer
        val parentW = binding.main.width.toFloat()
        val density = resources.displayMetrics.density

        isExtraMiniPlayer = false
        stashedOnLeft = onLeft
        stashedY = targetY

        //Vị tí cột x của player khi được giấu
        val stashX = if (onLeft) -player.width.toFloat() else parentW

        player.animate()
            .scaleX(1f)
            .scaleY(1f)
            .x(stashX)
            .y(targetY)
            .alpha(0f)
            .setDuration(220)
            .start()

        //Set nút restore
        btnRestore.setBackgroundResource(
            if (onLeft) R.drawable.bg_restore_tab_left else R.drawable.bg_restore_tab_right
        )
        btnRestore.setImageResource(
            if (onLeft) R.drawable.ic_chevron_right else R.drawable.ic_chevron_left
        )

        //Set kích thước cho nút restore
        val btnW = (22f * density).toInt()
        val btnH = (80f * density).toInt()
        //Định vị vị trí của nút restore
        btnRestore.x = if (onLeft) 0f else parentW - btnW
        btnRestore.y = targetY + (player.height - btnH) / 2f

        btnRestore.isVisible = true
    }

    private fun restoreMiniPlayer() {
        val player = binding.lyYoutubePlayerView
        val btnRestore = binding.btnRestoreMiniPlayer
        val parentW = binding.main.width.toFloat()
        val marginL = 12f * resources.displayMetrics.density

        btnRestore.isVisible = false

        //Lấy vị trí x dựa vào hướng
        val targetX = if (stashedOnLeft) {
            marginL
        } else {
            parentW - player.width - marginL
        }

        player.animate().cancel()
        player.animate()
            .x(targetX)
            .y(stashedY)
            .alpha(1f)
            .setDuration(220)
            .start()
    }

    private fun expandMiniPlayer() {
        val player = binding.lyYoutubePlayerView
        player.animate().cancel()

        binding.btnRestoreMiniPlayer.isVisible = false
        binding.miniPlayerControls.root.isVisible = false
        binding.miniPlayerControls.root.alpha = 0f
        isExtraMiniPlayer = false

        // Lưu vị trí/kích thước thực tế hiện tại để MotionLayout nội suy thẳng từ đúng chỗ đang đứng
        isExpandingFromMini = true
        expandStartTransX = player.translationX
        expandStartTransY = player.translationY
        expandStartVisualW = player.width * player.scaleX
        expandStartAlpha = player.alpha

        binding.main.enableTransition(R.id.transition_minimize, true)
        binding.main.transitionToState(R.id.start)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE)
    }

    fun applyOrientation(isLandscape: Boolean) {
        //Tắt transition
        binding.main.enableTransition(R.id.transition_minimize, !isLandscape && !binding.main.isMinimized())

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
        binding.lyYoutubePlayerView.animate().cancel()
        binding.btnRestoreMiniPlayer.animate().cancel()
        if (isRemoving) {
            val window = requireActivity().window
            WindowCompat.getInsetsController(window, window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
            requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            viewModel.setCurrentVideoId("")
        }
        binding.youtubePlayerView.release()
        super.onDestroyView()
        _binding = null
    }
}
