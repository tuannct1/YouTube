package com.hvacpro.faultcodes.youtube.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.databinding.ActivityHomeBinding
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle.State
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hvacpro.faultcodes.youtube.ui.QuickPlay.QuickPlayActivity

class HomeActivity : AppCompatActivity() {
    val categories = mutableListOf("Home", "Subs", "Music", "Live", "More")
    private lateinit var binding : ActivityHomeBinding
    val viewModel : HomeViewModel by viewModels<HomeViewModel>()
    private val videoAdapter = VideoHomeAdapter(mutableListOf(), :: onClick)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupRecyclerViews()
        lifecycleScope.launch {
            repeatOnLifecycle(State.STARTED) {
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
    fun onClick(int : String){
        val intent = Intent(this, QuickPlayActivity::class.java)
        intent.putExtra("videoId", int)
        intent.putStringArrayListExtra("videoIds", videoAdapter.getListID())
        startActivity(intent)
    }

}