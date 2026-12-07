package com.hvacpro.faultcodes.youtube.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {
    val categories = mutableListOf("Home", "Subs", "Music", "Live", "More")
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
        binding.rvVideos.adapter = VideoHomeAdapter()
    }
}