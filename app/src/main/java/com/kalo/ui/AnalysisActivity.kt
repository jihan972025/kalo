package com.kalo.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.net.Uri
import android.os.Bundle
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.Log
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.kalo.R
import com.kalo.api.RetrofitClient
import com.kalo.api.GeminiRequest
import com.kalo.api.GeminiContent
import com.kalo.api.GeminiPart
import com.kalo.api.InlineData
import com.kalo.databinding.ActivityAnalysisBinding
import com.kalo.model.FoodAnalysis
import com.kalo.model.Ingredient
import com.kalo.util.ImageUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File

class AnalysisActivity : BaseActivity() {
    private lateinit var binding: ActivityAnalysisBinding
    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnalysisBinding.inflate(layoutInflater)
        setContentView(binding.root)

        imageUri = Uri.parse(intent.getStringExtra("imageUri"))

        setupUI()
        startAnalysis()
    }

    private fun setupUI() {
        // Load and blur background image
        imageUri?.let { uri ->
            try {
                val file = File(uri.path!!)
                val bitmap = ImageUtil.loadRotatedBitmap(file) // Load with correct rotation
                val blurredBitmap = blurBitmap(bitmap, 25f)
                binding.backgroundImage.setImageBitmap(blurredBitmap)
            } catch (e: Exception) {
                Log.e(TAG, "Error loading image", e)
            }
        }

        // Start animations after layout is drawn
        binding.root.post {
            startScannerAnimation()
        }

        // Start loading dots animation
        startLoadingDotsAnimation()
    }

    private fun blurBitmap(bitmap: Bitmap, radius: Float): Bitmap {
        val output = Bitmap.createBitmap(bitmap)
        val rs = RenderScript.create(this)
        val script = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
        val tmpIn = Allocation.createFromBitmap(rs, bitmap)
        val tmpOut = Allocation.createFromBitmap(rs, output)
        script.setRadius(radius)
        script.setInput(tmpIn)
        script.forEach(tmpOut)
        tmpOut.copyTo(output)
        rs.destroy()
        return output
    }

    private fun startScannerAnimation() {
        val screenHeight = binding.root.height.toFloat()

        // Animate from top (0) to bottom (screenHeight - scannerBar height)
        val animator = ObjectAnimator.ofFloat(
            binding.scannerBar,
            "translationY",
            0f,
            screenHeight - binding.scannerBar.height
        )
        animator.duration = 4000 // 4 seconds for complete cycle
        animator.repeatCount = ValueAnimator.INFINITE
        animator.repeatMode = ValueAnimator.REVERSE // Goes up and down
        animator.interpolator = AccelerateDecelerateInterpolator() // Smooth ease in/out
        animator.start()

        Log.d(TAG, "Scanner animation started: height=$screenHeight")
    }

    private fun startLoadingDotsAnimation() {
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3)

        lifecycleScope.launch {
            var index = 0
            while (true) {
                dots.forEach { it.alpha = 0.3f }
                dots[index % 3].alpha = 1f
                index++
                delay(400)
            }
        }
    }

    private fun startAnalysis() {
        Log.d(TAG, "=== startAnalysis() called ===")
        Log.d(TAG, "imageUri: $imageUri")

        lifecycleScope.launch {
            try {
                Log.d(TAG, "Coroutine launched successfully")

                if (imageUri == null) {
                    Log.e(TAG, "imageUri is null!")
                    showError("Image URI is null")
                    return@launch
                }

                val filePath = imageUri?.path
                Log.d(TAG, "Image file path: $filePath")

                val file = File(filePath ?: return@launch)
                Log.d(TAG, "File created: exists=${file.exists()}, size=${file.length()}, path=${file.absolutePath}")

                if (!file.exists()) {
                    Log.e(TAG, "Image file does not exist!")
                    showError("Image file not found")
                    return@launch
                }

                // Load and encode image as base64 (optimized like foodcal)
                Log.d(TAG, "Loading and encoding image to base64...")

                // Decode with inSampleSize for memory efficiency
                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeFile(file.absolutePath, options)

                // Calculate inSampleSize - reduced to 512 for smaller size
                val maxSize = 512
                options.inSampleSize = calculateInSampleSize(options, maxSize, maxSize)
                options.inJustDecodeBounds = false

                // Decode bitmap
                var bitmap = BitmapFactory.decodeFile(file.absolutePath, options)
                    ?: throw IllegalStateException("Failed to decode image")

                // Fix rotation
                bitmap = ImageUtil.loadRotatedBitmap(file)

                // Scale to max size while maintaining aspect ratio
                val width = bitmap.width
                val height = bitmap.height

                if (width > maxSize || height > maxSize) {
                    val ratio = width.toFloat() / height.toFloat()
                    val newWidth: Int
                    val newHeight: Int

                    if (width > height) {
                        newWidth = maxSize
                        newHeight = (maxSize / ratio).toInt()
                    } else {
                        newHeight = maxSize
                        newWidth = (maxSize * ratio).toInt()
                    }

                    val scaledBitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
                    if (scaledBitmap != bitmap) {
                        bitmap.recycle()
                    }
                    bitmap = scaledBitmap
                }

                // Compress to JPEG with lower quality for smaller size
                val outputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
                val imageBytes = outputStream.toByteArray()
                val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

                // Clean up
                bitmap.recycle()

                val fileSizeKB = file.length() / 1024
                val base64SizeKB = base64Image.length / 1024
                Log.d(TAG, "Input file size: ${fileSizeKB}KB")
                Log.d(TAG, "Base64 encoded size: ${base64SizeKB}KB")
                Log.d(TAG, "Compression ratio: ${if (fileSizeKB > 0) (base64SizeKB * 100 / fileSizeKB) else 0}%")

                // Prepare Gemini API request
                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(
                            parts = listOf(
                                GeminiPart(
                                    inlineData = InlineData(
                                        mimeType = "image/jpeg",
                                        data = base64Image
                                    )
                                ),
                                GeminiPart(
                                    text = """Analyze this food image and provide the following information in JSON format:
{
  "foodName": "name of the dish",
  "confidence": 95,
  "ingredients": [
    {"name": "ingredient1", "calories": 100},
    {"name": "ingredient2", "calories": 150}
  ],
  "totalCalories": 250,
  "protein": 30,
  "carbs": 45,
  "fat": 15
}

Important:
- List only UNIQUE ingredients, no duplicates
- Provide realistic calorie and nutrition estimates
- protein, carbs, fat should be in grams (g)
- Return ONLY valid JSON, no markdown or explanation"""
                                )
                            )
                        )
                    )
                )

                Log.d(TAG, "Calling Gemini API with key: ${RetrofitClient.API_KEY.take(20)}...")

                val response = RetrofitClient.geminiApi.analyzeImage(
                    apiKey = RetrofitClient.API_KEY,
                    request = request
                )

                Log.d(TAG, "API call completed. Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "Response body: $body")

                    val content = body.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    Log.d(TAG, "API Response SUCCESS: $content")

                    val foodAnalysis = parseFoodAnalysis(content ?: "")

                    if (foodAnalysis != null) {
                        Log.d(TAG, "Food analysis parsed: ${foodAnalysis.foodName}")

                        // Navigate to result screen immediately
                        Log.d(TAG, "Navigating to ResultActivity")
                        val intent = Intent(this@AnalysisActivity, ResultActivity::class.java)
                        intent.putExtra("foodAnalysis", foodAnalysis)
                        intent.putExtra("imageUri", imageUri.toString())
                        startActivity(intent)
                        finish()
                    } else {
                        // Parsing failed - show error and go back to camera
                        Log.e(TAG, "Failed to parse food analysis")
                        showRetakeMessage("다시 촬영하세요")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(TAG, "API Error - Code: ${response.code()}, Message: ${response.message()}")
                    Log.e(TAG, "Error body: $errorBody")

                    // Parse error response and check for error code 1305
                    val errorCode = try {
                        val gson = Gson()
                        val errorJson = gson.fromJson(errorBody, com.google.gson.JsonObject::class.java)
                        val error = errorJson.getAsJsonObject("error")
                        error.get("code")?.asString ?: ""
                    } catch (e: Exception) {
                        ""
                    }

                    // If error code is 1305 (Rate Limit), show retake message
                    if (errorCode == "1305") {
                        Log.e(TAG, "Rate limit error (1305) - returning to camera")
                        showRetakeMessage("다시 촬영하세요")
                    } else {
                        // For other errors, show error dialog
                        val errorMessage = try {
                            val gson = Gson()
                            val errorJson = gson.fromJson(errorBody, com.google.gson.JsonObject::class.java)
                            val error = errorJson.getAsJsonObject("error")
                            val code = error.get("code")?.asString ?: "Unknown"
                            val message = error.get("message")?.asString ?: "Unknown error"
                            "API Error\nCode: $code\nMessage: $message"
                        } catch (e: Exception) {
                            "Failed to analyze image\nHTTP ${response.code()}: ${response.message()}"
                        }

                        showError(errorMessage)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Analysis failed with exception: ${e.javaClass.simpleName}")
                Log.e(TAG, "Exception message: ${e.message}")
                e.printStackTrace()

                val errorMessage = "Analysis Error\n${e.javaClass.simpleName}\n${e.message ?: "Unknown error"}"
                showError(errorMessage)
            }
        }
    }

    private fun parseFoodAnalysis(content: String): FoodAnalysis? {
        // Try to parse JSON response from Gemini API
        return try {
            // Extract JSON from markdown code block if present
            val jsonContent = if (content.contains("```json")) {
                content.substringAfter("```json").substringBefore("```").trim()
            } else if (content.contains("```")) {
                content.substringAfter("```").substringBefore("```").trim()
            } else if (content.contains("{")) {
                content.substring(content.indexOf("{"), content.lastIndexOf("}") + 1)
            } else {
                content
            }

            val gson = Gson()
            val analysis = gson.fromJson(jsonContent, FoodAnalysis::class.java)

            // Remove duplicate ingredients
            val uniqueIngredients = analysis.ingredients.distinctBy { it.name.lowercase() }

            // Recalculate total calories based on unique ingredients
            val recalculatedTotal = uniqueIngredients.sumOf { it.calories }

            analysis.copy(
                ingredients = uniqueIngredients,
                totalCalories = recalculatedTotal
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing JSON", e)
            Log.e(TAG, "Content: $content")
            // Return null to indicate parsing failure
            null
        }
    }

    private fun showRetakeMessage(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            // Go back to camera screen
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showError(message: String) {
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("Analysis Failed")
                .setMessage(message)
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }

    companion object {
        private const val TAG = "AnalysisActivity"

        private fun calculateInSampleSize(
            options: BitmapFactory.Options,
            reqWidth: Int,
            reqHeight: Int
        ): Int {
            val (height: Int, width: Int) = options.outHeight to options.outWidth
            var inSampleSize = 1

            if (height > reqHeight || width > reqWidth) {
                val halfHeight: Int = height / 2
                val halfWidth: Int = width / 2

                while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                    inSampleSize *= 2
                }
            }
            return inSampleSize
        }
    }
}
