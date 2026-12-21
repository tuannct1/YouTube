package com.hvacpro.faultcodes.youtube.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hvacpro.faultcodes.youtube.databinding.FragmentHomeBinding
import com.hvacpro.faultcodes.youtube.ui.common.VideoAdapter
import com.hvacpro.faultcodes.youtube.ui.quickPlay.QuickPlayViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    val categories = mutableListOf("Home", "Subs", "Music", "Live", "More")

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    val viewModel: HomeViewModel by viewModels()
    val viewModel2: QuickPlayViewModel by activityViewModels()
    private val videoAdapter = VideoAdapter(mutableListOf(), ::onClick)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerViews()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(State.STARTED) {
                viewModel.uiState.collect { videoAdapter.submitList(it) }
            }
        }
    }

    private fun setupRecyclerViews() {
        binding.rvCategoryTabs.adapter = CategoryHomeAdapter(categories)
        binding.rvVideos.adapter = videoAdapter

        val layoutManager = binding.rvVideos.layoutManager as LinearLayoutManager
        binding.rvVideos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lastVisible = layoutManager.findLastVisibleItemPosition()
                if (lastVisible >= layoutManager.itemCount - 2) viewModel.loadScroll()
            }
        })
    }

    fun onClick(videoId: String) {
        viewModel2.setCurrentVideoId(videoId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}