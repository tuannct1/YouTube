package com.hvacpro.faultcodes.youtube.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.hvacpro.faultcodes.youtube.BuildConfig
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.data.model.VideoResponse
import com.hvacpro.faultcodes.youtube.data.remote.RetrofitClient
import com.hvacpro.faultcodes.youtube.databinding.ActivityHomeBinding
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {
    val categories = mutableListOf("Home", "Subs", "Music", "Live", "More")
    val list = mutableListOf<VideoItem>()
    val adapter = VideoHomeAdapter(list)

    private lateinit var binding : ActivityHomeBinding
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
        binding.rvCategoryTabs.adapter = CategoryHomeAdapter(categories)
        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter

        lifecycleScope.launch {

            try {
                 val response = RetrofitClient.youTubeApiService.getVideos(
                    part = "snippet,statistics",
                    chart = "mostPopular",
                    regionCode = "VN",
                    maxResults = 5,
                    apiKey = BuildConfig.YOUTUBE_API_KEY
                )
                adapter.submitList(response.items)
                Log.d("API_TEST", "Số video: ${response.items.size}")
                Log.d("API_TEST", "Video đầu: ${response.items.firstOrNull()?.snippet?.title}")
            } catch (e: Exception) {
                Log.e("API_TEST", "Lỗi gọi API", e)
            }

        }

    }
}