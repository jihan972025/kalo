package com.kalo.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.kalo.R
import com.kalo.databinding.ActivityHomeBinding
import com.kalo.util.FoodDatabase
import java.io.File

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWellnessFeed()
        setupBottomNavigation()
    }

    private fun setupWellnessFeed() {
        // Load actual photos from storage
        val photoFiles = getPhotoFiles()

        binding.recyclerWellnessFeed.apply {
            layoutManager = GridLayoutManager(this@HomeActivity, 3)
            adapter = WellnessFeedAdapter(photoFiles) { photoFile ->
                openPhotoAnalysis(photoFile)
            }
        }
    }

    private fun openPhotoAnalysis(photoFile: File) {
        // Get food analysis from database
        val foodDatabase = FoodDatabase(this)
        // Convert file path to URI format for database lookup (stored as file:// URIs)
        val fileUri = Uri.fromFile(photoFile).toString()
        val foodEntry = foodDatabase.getFoodEntryByImagePath(fileUri)

        if (foodEntry != null) {
            // If analysis exists, show result screen
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("foodAnalysis", foodEntry.toFoodAnalysis())
            intent.putExtra("imageUri", fileUri)
            startActivity(intent)
        } else {
            // If no analysis, start MainActivity to analyze
            val photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                photoFile
            )
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("imageUri", photoUri.toString())
            startActivity(intent)
        }
    }

    private fun getPhotoFiles(): List<File> {
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, resources.getString(R.string.app_name))
        }

        val outputDir = if (mediaDir != null && mediaDir.exists()) {
            mediaDir
        } else {
            filesDir
        }

        return outputDir.listFiles { file ->
            file.extension.lowercase() in listOf("jpg", "jpeg", "png")
        }?.sortedByDescending { it.lastModified() }?.toList() ?: emptyList()
    }

    private fun setupBottomNavigation() {
        // Home - current page (do nothing)
        binding.navHome.setOnClickListener {
            // Already on Home
        }

        // Analyze
        binding.navAnalyze.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        // History
        binding.navHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        // Profile
        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    // Adapter for wellness feed grid
    private class WellnessFeedAdapter(
        private val photoFiles: List<File>,
        private val onPhotoClick: (File) -> Unit
    ) : RecyclerView.Adapter<WellnessFeedAdapter.ViewHolder>() {

        class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
            val imageView: ImageView = view.findViewById(R.id.imageFood)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_wellness_feed, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val photoFile = photoFiles[position]

            // Load image using BitmapFactory with memory optimization
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(photoFile.absolutePath, options)

            // Calculate sample size to reduce memory usage
            val imageHeight = options.outHeight
            val imageWidth = options.outWidth
            val reqSize = 400 // Target size for grid thumbnail

            var inSampleSize = 1
            if (imageHeight > reqSize || imageWidth > reqSize) {
                val halfHeight = imageHeight / 2
                val halfWidth = imageWidth / 2
                while ((halfHeight / inSampleSize) >= reqSize && (halfWidth / inSampleSize) >= reqSize) {
                    inSampleSize *= 2
                }
            }

            options.inJustDecodeBounds = false
            options.inSampleSize = inSampleSize

            var bitmap = BitmapFactory.decodeFile(photoFile.absolutePath, options)

            // Fix orientation using EXIF data
            bitmap = rotateBitmapIfNeeded(bitmap, photoFile.absolutePath)

            holder.imageView.setImageBitmap(bitmap)

            // Set click listener
            holder.itemView.setOnClickListener {
                onPhotoClick(photoFile)
            }
        }

        override fun getItemCount() = photoFiles.size

        private fun rotateBitmapIfNeeded(bitmap: Bitmap, imagePath: String): Bitmap {
            val exif = ExifInterface(imagePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                else -> return bitmap
            }

            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
    }
}
