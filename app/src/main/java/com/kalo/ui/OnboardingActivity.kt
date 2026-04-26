package com.kalo.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.kalo.R
import com.kalo.databinding.ActivityOnboardingBinding
import com.kalo.utils.LocaleHelper

class OnboardingActivity : AppCompatActivity() {

    lateinit var binding: ActivityOnboardingBinding
    private lateinit var adapter: OnboardingPagerAdapter

    // Location permission launcher
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Permission result handled, continue to app
        navigateToHome()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if onboarding has been completed
        val prefs = getSharedPreferences("kalo_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("onboarding_completed", false)) {
            navigateToHome()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupButtons()
    }

    private fun setupViewPager() {
        adapter = OnboardingPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // Setup dots indicator
        TabLayoutMediator(binding.dotsIndicator, binding.viewPager) { _, _ -> }.attach()

        // Configure TabLayout dots to be perfect circles
        binding.dotsIndicator.post {
            val tabs = binding.dotsIndicator.getChildAt(0) as? android.view.ViewGroup
            tabs?.let {
                for (i in 0 until it.childCount) {
                    val tab = it.getChildAt(i)
                    tab.minimumWidth = 0
                    tab.minimumHeight = 0
                    tab.setPadding(0, 0, 0, 0)
                    val params = tab.layoutParams as? android.view.ViewGroup.MarginLayoutParams
                    params?.width = dpToPx(10)
                    params?.height = dpToPx(10)
                    params?.setMargins(dpToPx(12), 0, dpToPx(12), 0)
                    tab.layoutParams = params
                }
            }
        }

        // Handle page changes
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                // Refresh page 4 data when navigating to it
                if (position == 3) {
                    adapter.refreshPage4()
                }

                // Update button text based on position
                if (position == 0) {
                    binding.btnBack.text = getString(R.string.skip)
                } else {
                    binding.btnBack.text = getString(R.string.back)
                }

                if (position == adapter.itemCount - 1) {
                    binding.btnNext.text = getString(R.string.get_started)
                } else {
                    binding.btnNext.text = getString(R.string.next)
                }
            }
        })
    }

    private fun setupButtons() {
        binding.btnNext.setOnClickListener {
            // Save current page data before navigation
            adapter.saveCurrentPageData()

            val currentItem = binding.viewPager.currentItem

            if (currentItem < adapter.itemCount - 1) {
                // Go to next page
                binding.viewPager.currentItem = currentItem + 1
            } else {
                // Complete onboarding
                completeOnboarding()
            }
        }

        binding.btnBack.setOnClickListener {
            // Save current page data before navigation
            adapter.saveCurrentPageData()

            val currentItem = binding.viewPager.currentItem

            if (currentItem > 0) {
                // Go to previous page
                binding.viewPager.currentItem = currentItem - 1
            } else {
                // Skip onboarding from first page
                completeOnboarding()
            }
        }
    }

    private fun completeOnboarding() {
        // Save selected language
        val selectedLanguage = adapter.getSelectedLanguageCode()
        LocaleHelper.setLocale(this, selectedLanguage)

        // Mark onboarding as completed
        val prefs = getSharedPreferences("kalo_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("onboarding_completed", true).apply()

        // Request location permissions
        requestLocationPermissions()
    }

    private fun requestLocationPermissions() {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Check if permissions are already granted
        val allGranted = permissionsToRequest.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            // Permissions already granted, navigate to home
            navigateToHome()
        } else {
            // Request permissions
            locationPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    fun updateLanguage(languageCode: String) {
        // Save language preference
        LocaleHelper.setLocale(this, languageCode)

        // Debug log
        android.util.Log.d("OnboardingActivity", "Language changed to: $languageCode")

        // Update resources without restarting activity
        val newContext = LocaleHelper.updateResources(this, languageCode)
        resources.updateConfiguration(newContext.resources.configuration, newContext.resources.displayMetrics)

        // Recreate adapter to update all pages with new language
        adapter = OnboardingPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // Reattach tab indicator BEFORE navigation to prevent animation
        TabLayoutMediator(binding.dotsIndicator, binding.viewPager) { _, _ -> }.attach()

        // Reconfigure TabLayout dots immediately
        val tabs = binding.dotsIndicator.getChildAt(0) as? android.view.ViewGroup
        tabs?.let {
            for (i in 0 until it.childCount) {
                val tab = it.getChildAt(i)
                tab.minimumWidth = 0
                tab.minimumHeight = 0
                tab.setPadding(0, 0, 0, 0)
                val params = tab.layoutParams as? android.view.ViewGroup.MarginLayoutParams
                params?.width = dpToPx(10)
                params?.height = dpToPx(10)
                params?.setMargins(dpToPx(12), 0, dpToPx(12), 0)
                tab.layoutParams = params
            }
        }

        // Navigate to page 2 without animation AFTER configuring tabs
        binding.viewPager.post {
            binding.viewPager.setCurrentItem(1, false)
        }

        // Update button texts with proper localized strings
        binding.btnBack.text = getString(R.string.back)
        binding.btnNext.text = getString(R.string.next)
    }

}
