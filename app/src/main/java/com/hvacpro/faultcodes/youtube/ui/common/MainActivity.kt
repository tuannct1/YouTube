package com.hvacpro.faultcodes.youtube.ui.common

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.databinding.ActivityMainBinding
import com.hvacpro.faultcodes.youtube.ui.home.HomeFragment
import com.hvacpro.faultcodes.youtube.ui.quickPlay.QuickPlayFragment
import com.hvacpro.faultcodes.youtube.ui.quickPlay.QuickPlayViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val viewModel : QuickPlayViewModel by viewModels()
    private lateinit var binding : ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.player_container, HomeFragment())
                .commit()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.currentVideoId.collect { id ->
                    if (id != "") {
                        val existing = supportFragmentManager.findFragmentByTag("QuickPlayFragment")
                        if (existing == null) {
                            supportFragmentManager.beginTransaction()
                                .add(R.id.player_container, QuickPlayFragment(), "QuickPlayFragment")
                                .addToBackStack(null)
                                .commit()
                        }
                    }
                }
            }
        }
    }
}