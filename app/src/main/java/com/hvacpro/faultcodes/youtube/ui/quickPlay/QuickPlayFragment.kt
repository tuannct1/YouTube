package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import androidx.annotation.RequiresApi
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
import com.hvacpro.faultcodes.youtube.data.local.VideoRoomEntity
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
    private lateinit var listVideo: List<VideoRoomEntity>

    private var isPlaying = false
    private var currentSecond = 0f
    private var areControlsVisible = false
    private var isExtraMiniPlayer = false
    private var isExpandingFromMini = false
    private lateinit var container: View
    val playerRect = Rect()
    var isTouchInPlayer = false
    var lastRawX = 0f
    var lastRawY = 0f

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
        setupPlayer()
        setupControls()
        setupPlayerGestures()

        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            applyOrientation(true)
        }
    }

    private fun updateVideoInfo(id: String) {
        val currentVideo = viewModel.getCurrentVideo() ?: return
        headerAdapter.submit(
            VideoHeader(
                currentVideo.title,
                currentVideo.channelAvatarUrl,
                FormatUtils.formatViewCount(currentVideo.viewCount),
                FormatUtils.formatLikeCount(currentVideo.likeCount),
                FormatUtils.formatPublishedAt(currentVideo.publishedAt),
                FormatUtils.formatCommentCount(currentVideo.commentCount),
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

    @SuppressLint("SourceLockedOrientationActivity")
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
            if (isPlaying) {
                youTubePlayer.pause()
            } else {
                youTubePlayer.play()
            }
        }

        binding.miniPlayerControls.imgMiniClose.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupPlayerGestures() {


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
            //Kiểm tra xem điểm chạm có chạm vào player view không
            if(event.actionMasked == MotionEvent.ACTION_DOWN){

                //Lấy vùng của player view sau đó kiểm tra điểm chạm có thuộc nó không
                binding.lyYoutubePlayerView.getHitRect(playerRect)
                isTouchInPlayer = playerRect.contains(event.x.toInt(), event.y.toInt())

                //Lưu trạng thái lúc down để tính move
                lastRawX = event.rawX
                lastRawY = event.rawY
            }
            if(isTouchInPlayer){
                gestureDetector.onTouchEvent(event)
            }

            //Trả false nếu ở trạng thái mini và không chạm vào player view
            if((binding.main.isMinimized() && !isTouchInPlayer) ||
                //Hoặc đang ở màn hình xem thường không quay ngang
                (isTouchInPlayer && !binding.main.isMinimized() && resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE)
                ){
                false
            }
            //Kiểm tra nếu player view đang mini và bị chạm vào
            else if(binding.main.isMinimized() && isTouchInPlayer){
                //Nếu action move thì kéo view
                if(event.actionMasked == MotionEvent.ACTION_MOVE){
                    binding.lyYoutubePlayerView.translationX += event.rawX - lastRawX
                    binding.lyYoutubePlayerView.translationY += event.rawY - lastRawY
                    lastRawX = event.rawX
                    lastRawY = event.rawY
                }
                //Nếu nhấc tay thì tính lại vị trí của player view
                if(event.actionMasked == MotionEvent.ACTION_UP){
                    snapOrStashMiniPlayer()
                }
                true
            }
            else{
                true
            }
        }

        binding.main.setTransitionListener(object : TransitionAdapter() {
            override fun onTransitionChange(
                motionLayout: MotionLayout?,
                startId: Int,
                endId: Int,
                progress: Float
            ) {
                if (!isExpandingFromMini && progress > 0.8f) {
                    binding.miniPlayerControls.root.isVisible = true
                    binding.miniPlayerControls.root.alpha = ((progress - 0.8f) / 0.2f).coerceIn(0f, 1f)
                } else {
                    binding.miniPlayerControls.root.isVisible = false
                    binding.miniPlayerControls.root.alpha = 0f
                }
            }

            override fun onTransitionCompleted(motionLayout: MotionLayout?, currentId: Int) {
                isExpandingFromMini = false
                if (currentId == R.id.end) {
                    binding.miniPlayerControls.root.isVisible = true
                    binding.miniPlayerControls.root.alpha = 1f
                    hideControls()
                    motionLayout?.enableTransition(R.id.transition_minimize, false)
                } else {
                    binding.miniPlayerControls.root.isVisible = false
                    binding.miniPlayerControls.root.alpha = 0f
                }
            }
        })
    }

    private fun toggleExtraMiniPlayer() {
        val player = binding.lyYoutubePlayerView
        if(!isExtraMiniPlayer){
            player.animate()
                .x(2f)
                .scaleX(1.6f)
                .scaleY(1.6f)
                .start()
            isExtraMiniPlayer = !isExtraMiniPlayer
        }
        else{
            player.animate()
                .scaleX(1f)
                .scaleY(1f)
                .start()
            isExtraMiniPlayer = !isExtraMiniPlayer
        }
    }
    private fun snapOrStashMiniPlayer() {
        val density = resources.displayMetrics.density
        val marginHorizontal = 8 * density
        val marginTop = 85 * density
        val marginBottom = 62 * density

        val player = binding.lyYoutubePlayerView
        val parent = binding.main

        var stashStatus = false
        if(player.x <  - player.width* 0.3){
            stashMiniPlayer(true, player.y)
            stashStatus = true
        }
        if(player.x + player.width > parent.width + player.width * 0.3){
            stashMiniPlayer(false, player.y)
            stashStatus = true
        }
        if(!stashStatus){
            // tâm của mini player
            val centerX = player.x + player.width / 2f
            val centerY = player.y + player.height / 2f

            // hút về cạnh trái hoặc phải
            val targetX = if (centerX > parent.width / 2f) {
                parent.width - player.width - marginHorizontal
            } else {
                marginHorizontal
            }
            // hút về cạnh trên hoặc dưới
            var targetY = if (centerY > parent.height / 2f) {
                parent.height - player.height - marginBottom
            } else {
                marginTop
            }
            if(!isExtraMiniPlayer){
                player.animate()
                    .setDuration(200)
                    .x(targetX)
                    .y(targetY)
                    .start()
            }
            else{
                targetY += if(centerY > parent.height / 2f) - player.height * 0.3f else player.height * 0.3f
                player.animate()
                    .setDuration(200)
                    .x((parent.width - player.width)/2f)
                    .y(targetY)
                    .start()
            }
        }
    }
    private fun stashMiniPlayer(onLeft: Boolean, targetY: Float){
        val density = resources.displayMetrics.density
        val player = binding.lyYoutubePlayerView
        val parent = binding.main
        val btnRestore = binding.btnRestoreMiniPlayer
        val a = if(isExtraMiniPlayer) player.width * 0.375f else 0f

        if(onLeft){
            player.x = - player.width.toFloat() - a
            btnRestore.x = 0f
            btnRestore.setImageResource(R.drawable.ic_chevron_right)
            btnRestore.setBackgroundResource(R.drawable.bg_restore_tab_left)
        }
        else{
            player.x = parent.width.toFloat() + a
            btnRestore.x = parent.width - 22 * density
            btnRestore.setImageResource(R.drawable.ic_chevron_left)
            btnRestore.setBackgroundResource(R.drawable.bg_restore_tab_right)
    }
        btnRestore.y = targetY
        btnRestore.isVisible = true
}

    private fun restoreMiniPlayer() {
        val btnRestore = binding.btnRestoreMiniPlayer
        val parent = binding.main
        val player = binding.lyYoutubePlayerView
        val targetX = if(btnRestore.x == 0f) 1f else parent.width - player.width.toFloat()
        player.animate()
            .x(targetX)
            .withEndAction {
                snapOrStashMiniPlayer()
            }
            .start()
        btnRestore.isVisible = false

    }

    private fun expandMiniPlayer() {
        val player = binding.lyYoutubePlayerView
        player.animate().cancel()

        binding.btnRestoreMiniPlayer.isVisible = false
        binding.miniPlayerControls.root.isVisible = false
        binding.miniPlayerControls.root.alpha = 0f
        isExtraMiniPlayer = false
        isExpandingFromMini = true

        player.animate()
            .translationX(0f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(600)
            .start()

        binding.main.enableTransition(R.id.transition_minimize, true)
        binding.main.transitionToState(R.id.start)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE)
    }

    fun applyOrientation(isLandscape: Boolean){
        //Tắt transition nếu màn xoay ngang hoặc đang ở chế độ miniplay
        binding.main.enableTransition(R.id.transition_minimize, !isLandscape && !binding.main.isMinimized())
        val startSet = binding.main.getConstraintSet(R.id.start)
        val window = requireActivity().window
        val controller = WindowCompat.getInsetsController(window, window.decorView)

        if(isLandscape){
            startSet.setDimensionRatio(R.id.ly_youtube_player_view, null)
            startSet.connect(
                R.id.ly_youtube_player_view,
                ConstraintSet.BOTTOM,
                ConstraintSet.PARENT_ID,
                ConstraintSet.BOTTOM
            )
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if(!binding.main.isMinimized()) controller.hide(WindowInsetsCompat.Type.systemBars())
            }
        else{
            startSet.setDimensionRatio(R.id.ly_youtube_player_view, "16:9")
            startSet.clear(R.id.ly_youtube_player_view, ConstraintSet.BOTTOM)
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
