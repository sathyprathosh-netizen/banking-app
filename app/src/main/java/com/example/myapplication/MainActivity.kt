package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.myapplication.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)

        // Seed Firestore with demo data (no-op if already seeded)
        lifecycleScope.launch {
            try {
                UserRepository.seedIfNeeded()
                Log.d("MainActivity", "Firestore seed check complete")
            } catch (e: Exception) {
                Log.e("MainActivity", "Seed error: ${e.message}")
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val hideBottomNav = when (destination.id) {
                R.id.loginFragment -> true
                R.id.adminDashboardFragment -> true
                else -> false
            }
            binding.bottomNavigation.visibility = if (hideBottomNav) View.GONE else View.VISIBLE
        }
    }
}
