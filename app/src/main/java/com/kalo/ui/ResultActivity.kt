package com.kalo.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.exifinterface.media.ExifInterface
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.kalo.R
import com.kalo.databinding.ActivityResultBinding
import com.kalo.model.FoodAnalysis
import com.kalo.ui.adapter.IngredientAdapter
import com.kalo.util.ImageUtil
import com.kalo.util.FoodDatabase
import com.kalo.model.FoodEntry
import java.io.File

class ResultActivity : BaseActivity(), OnMapReadyCallback {
    private lateinit var binding: ActivityResultBinding
    private lateinit var ingredientAdapter: IngredientAdapter
    private var googleMap: GoogleMap? = null
    private var photoLocation: LatLng? = null
    private var currentFoodAnalysis: FoodAnalysis? = null
    private var currentImageUri: String? = null
    private lateinit var foodDatabase: FoodDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize database
        foodDatabase = FoodDatabase(this)

        // Initialize map
        binding.mapView.onCreate(savedInstanceState)
        binding.mapView.getMapAsync(this)

        val foodAnalysis = intent.getParcelableExtra<FoodAnalysis>("foodAnalysis")
        val imageUriString = intent.getStringExtra("imageUri")

        if (foodAnalysis != null) {
            displayResults(foodAnalysis, imageUriString)
        } else {
            Toast.makeText(this, "No analysis data available", Toast.LENGTH_SHORT).show()
            finish()
        }

        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapView.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.mapView.onLowMemory()
    }

    private fun displayResults(foodAnalysis: FoodAnalysis, imageUriString: String?) {
        // Store for later save
        currentFoodAnalysis = foodAnalysis
        currentImageUri = imageUriString

        // Display food image with correct rotation and extract GPS
        imageUriString?.let {
            try {
                val file = File(Uri.parse(it).path!!)
                val bitmap = ImageUtil.loadRotatedBitmap(file)
                binding.foodImage.setImageBitmap(bitmap)

                // Extract GPS from EXIF
                extractGpsFromImage(file.absolutePath)
            } catch (e: Exception) {
                // Fallback to Glide
                Glide.with(this)
                    .load(Uri.parse(it))
                    .centerCrop()
                    .into(binding.foodImage)
            }
        }

        // Display food name and confidence
        binding.foodName.text = foodAnalysis.foodName
        binding.confidenceText.text = getString(R.string.confidence_message, foodAnalysis.confidence)

        // Setup ingredients RecyclerView
        ingredientAdapter = IngredientAdapter(foodAnalysis.ingredients)
        binding.ingredientsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@ResultActivity)
            adapter = ingredientAdapter
        }

        // Display calories
        binding.totalCaloriesText.text = "${foodAnalysis.totalCalories} kcal"

        // Get daily goal from saved profile
        val sharedPref = getSharedPreferences("KaloPrefs", Context.MODE_PRIVATE)
        val dailyGoal = sharedPref.getInt("dailyGoal", 2150)
        binding.dailyLimitText.text = String.format("%,d", dailyGoal)

        // Display nutrition breakdown
        binding.tvProtein.text = "${foodAnalysis.protein}g"
        binding.tvCarbs.text = "${foodAnalysis.carbs}g"
        binding.tvFat.text = "${foodAnalysis.fat}g"
    }

    private fun setupClickListeners() {
        binding.btnRetake.setOnClickListener {
            // Go back to camera - clear all activities and start fresh MainActivity
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        binding.btnSave.setOnClickListener {
            saveFoodEntry()
        }

        // Bottom navigation
        binding.navHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        binding.navAnalyze.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        binding.navHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun extractGpsFromImage(imagePath: String) {
        try {
            android.util.Log.d("ResultActivity", "=== GPS EXTRACTION DEBUG ===")
            android.util.Log.d("ResultActivity", "Image path: $imagePath")
            android.util.Log.d("ResultActivity", "File exists: ${File(imagePath).exists()}")

            val exif = ExifInterface(imagePath)

            // Check all GPS-related EXIF tags
            val gpsLat = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE)
            val gpsLatRef = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF)
            val gpsLon = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE)
            val gpsLonRef = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF)
            val gpsProcessingMethod = exif.getAttribute(ExifInterface.TAG_GPS_PROCESSING_METHOD)
            val gpsDateStamp = exif.getAttribute(ExifInterface.TAG_GPS_DATESTAMP)

            android.util.Log.d("ResultActivity", "GPS_LATITUDE: $gpsLat")
            android.util.Log.d("ResultActivity", "GPS_LATITUDE_REF: $gpsLatRef")
            android.util.Log.d("ResultActivity", "GPS_LONGITUDE: $gpsLon")
            android.util.Log.d("ResultActivity", "GPS_LONGITUDE_REF: $gpsLonRef")
            android.util.Log.d("ResultActivity", "GPS_PROCESSING_METHOD: $gpsProcessingMethod")
            android.util.Log.d("ResultActivity", "GPS_DATESTAMP: $gpsDateStamp")

            val latLong = FloatArray(2)

            if (exif.getLatLong(latLong)) {
                val latitude = latLong[0].toDouble()
                val longitude = latLong[1].toDouble()

                photoLocation = LatLng(latitude, longitude)

                android.util.Log.d("ResultActivity", "✓ GPS data found: lat=$latitude, lng=$longitude")

                // Show location section
                binding.locationSection.visibility = View.VISIBLE
                binding.tvLocationName.text = getString(R.string.photo_location)

                // Update map if ready
                updateMapLocation()
            } else {
                // No GPS data
                android.util.Log.d("ResultActivity", "✗ No GPS data in photo (getLatLong returned false)")
                binding.locationSection.visibility = View.GONE
            }
        } catch (e: Exception) {
            // Error reading EXIF
            android.util.Log.e("ResultActivity", "✗ Error reading GPS data", e)
            binding.locationSection.visibility = View.GONE
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Configure map UI
        map.uiSettings.apply {
            isZoomControlsEnabled = false
            isScrollGesturesEnabled = false
            isZoomGesturesEnabled = false
            isRotateGesturesEnabled = false
            isTiltGesturesEnabled = false
        }

        updateMapLocation()
    }

    private fun updateMapLocation() {
        val location = photoLocation ?: return
        val map = googleMap ?: return

        map.clear()
        map.addMarker(
            MarkerOptions()
                .position(location)
                .title(getString(R.string.photo_location))
        )
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
    }

    private fun saveFoodEntry() {
        val analysis = currentFoodAnalysis ?: return

        val entry = FoodEntry(
            foodName = analysis.foodName,
            calories = analysis.totalCalories,
            protein = analysis.protein,
            carbs = analysis.carbs,
            fat = analysis.fat,
            imageUri = currentImageUri,
            latitude = photoLocation?.latitude,
            longitude = photoLocation?.longitude
        )

        val id = foodDatabase.insertFoodEntry(entry)
        if (id > 0) {
            Toast.makeText(this, R.string.saved_to_diary, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show()
        }
    }
}
