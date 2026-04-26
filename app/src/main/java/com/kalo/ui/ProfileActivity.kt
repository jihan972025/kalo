package com.kalo.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.kalo.R
import com.kalo.databinding.ActivityProfileBinding
import com.kalo.util.LocaleHelper
import kotlin.math.pow

class ProfileActivity : BaseActivity() {
    private lateinit var binding: ActivityProfileBinding
    private var selectedGender = "Male"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupActivityLevelSpinner()
        setupGenderButtons()
        setupInputListeners()
        setupLanguageSelector()
        setupSaveButton()
        setupBottomNavigation()

        // Load saved profile
        loadProfile()

        // Calculate initial values
        calculateMetrics()
    }

    private fun setupActivityLevelSpinner() {
        val activityLevels = resources.getStringArray(R.array.activity_levels)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, activityLevels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerActivity.adapter = adapter
        binding.spinnerActivity.setSelection(1) // Lightly Active

        // Add listener for activity level changes
        binding.spinnerActivity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                calculateMetrics()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupGenderButtons() {
        binding.btnMale.setOnClickListener {
            selectGender("Male")
        }

        binding.btnFemale.setOnClickListener {
            selectGender("Female")
        }

        binding.btnOther.setOnClickListener {
            selectGender("Other")
        }
    }

    private fun selectGender(gender: String) {
        selectedGender = gender

        // Reset all buttons - Figma unselected style
        binding.btnMale.apply {
            backgroundTintList = getColorStateList(R.color.figma_card_light_bg)
            setTextColor(getColor(R.color.figma_text_secondary))
            strokeColor = getColorStateList(R.color.outline_variant)
            strokeWidth = 1
        }
        binding.btnFemale.apply {
            backgroundTintList = getColorStateList(R.color.figma_card_light_bg)
            setTextColor(getColor(R.color.figma_text_secondary))
            strokeColor = getColorStateList(R.color.outline_variant)
            strokeWidth = 1
        }
        binding.btnOther.apply {
            backgroundTintList = getColorStateList(R.color.figma_card_light_bg)
            setTextColor(getColor(R.color.figma_text_secondary))
            strokeColor = getColorStateList(R.color.outline_variant)
            strokeWidth = 1
        }

        // Highlight selected button - Figma selected style
        val selectedButton = when (gender) {
            "Male" -> binding.btnMale
            "Female" -> binding.btnFemale
            else -> binding.btnOther
        }
        selectedButton.apply {
            backgroundTintList = getColorStateList(R.color.figma_primary)
            setTextColor(getColor(android.R.color.white))
            strokeWidth = 0
        }

        calculateMetrics()
    }

    private fun setupInputListeners() {
        // TextWatcher for real-time calculation
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculateMetrics()
            }
        }

        binding.etAge.addTextChangedListener(textWatcher)
        binding.etHeight.addTextChangedListener(textWatcher)
        binding.etWeight.addTextChangedListener(textWatcher)
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            saveProfile()
            Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfile() {
        val sharedPref = getSharedPreferences("kalo_prefs", Context.MODE_PRIVATE)

        val age = binding.etAge.text.toString().toIntOrNull() ?: 28
        val height = binding.etHeight.text.toString().toIntOrNull() ?: 175
        val weight = binding.etWeight.text.toString().toDoubleOrNull() ?: 72.5
        val activityLevel = binding.spinnerActivity.selectedItemPosition

        with(sharedPref.edit()) {
            // Save in both formats for compatibility
            putString("gender", selectedGender)
            putString("user_gender", selectedGender.lowercase())

            putString("age", age.toString())
            putInt("user_age", age)

            putString("height", height.toString())
            putInt("user_height", height)

            putString("weight", weight.toString())
            putInt("user_weight", weight.toInt())

            putInt("activityLevel", activityLevel)

            // Save calculated daily goal (from TDEE calculation)
            val bmr = when (selectedGender) {
                "Male" -> (10 * weight) + (6.25 * height) - (5 * age) + 5
                "Female" -> (10 * weight) + (6.25 * height) - (5 * age) - 161
                else -> (10 * weight) + (6.25 * height) - (5 * age) - 78
            }

            val activityMultiplier = when (activityLevel) {
                0 -> 1.2; 1 -> 1.375; 2 -> 1.55; 3 -> 1.725; else -> 1.9
            }

            val tdee = bmr * activityMultiplier
            val dailyGoal = (tdee - 190).toInt()
            putInt("dailyGoal", dailyGoal)

            apply()
        }
    }

    private fun loadProfile() {
        val sharedPref = getSharedPreferences("kalo_prefs", Context.MODE_PRIVATE)

        // Load gender (try both formats)
        val genderLower = sharedPref.getString("user_gender", null)
        val genderCap = sharedPref.getString("gender", null)
        selectedGender = when {
            genderLower != null -> genderLower.replaceFirstChar { it.uppercase() }
            genderCap != null -> genderCap
            else -> "Female"
        }

        // Load age (try both formats)
        val ageInt = sharedPref.getInt("user_age", 0)
        val ageStr = sharedPref.getString("age", "28")
        binding.etAge.setText(if (ageInt > 0) ageInt.toString() else ageStr)

        // Load height (try both formats)
        val heightInt = sharedPref.getInt("user_height", 0)
        val heightStr = sharedPref.getString("height", "175")
        binding.etHeight.setText(if (heightInt > 0) heightInt.toString() else heightStr)

        // Load weight (try both formats)
        val weightStr = sharedPref.getString("weight", null)
        val weightInt = sharedPref.getInt("user_weight", 0)
        binding.etWeight.setText(
            if (weightStr != null && weightStr != "0" && weightStr != "0.0") {
                weightStr
            } else if (weightInt > 0) {
                weightInt.toString()
            } else {
                "72.5"
            }
        )

        // Load activity level
        binding.spinnerActivity.setSelection(sharedPref.getInt("activityLevel", 1))

        // Update gender button selection
        selectGender(selectedGender)
    }

    private fun setupLanguageSelector() {
        // Language options
        val languages = arrayOf(
            getString(R.string.korean),
            getString(R.string.english),
            getString(R.string.japanese),
            getString(R.string.chinese),
            getString(R.string.spanish),
            getString(R.string.french),
            getString(R.string.german),
            getString(R.string.vietnamese),
            getString(R.string.thai),
            getString(R.string.portuguese)
        )

        val languageCodes = arrayOf("ko", "en", "ja", "zh", "es", "fr", "de", "vi", "th", "pt")

        // Setup spinner adapter
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter

        // Load saved language preference and set selection
        val currentLanguage = LocaleHelper.getLanguage(this)
        val currentIndex = languageCodes.indexOf(currentLanguage)
        if (currentIndex >= 0) {
            binding.spinnerLanguage.setSelection(currentIndex)
        }

        // Set up language change listener
        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val newLanguage = languageCodes[position]

                // Only change if different
                if (newLanguage != currentLanguage) {
                    LocaleHelper.setLocale(this@ProfileActivity, newLanguage)

                    // Show toast message
                    Toast.makeText(this@ProfileActivity, R.string.language_changed, Toast.LENGTH_LONG).show()

                    // Recreate activity to apply new language
                    recreate()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupBottomNavigation() {
        // Find custom navigation views from included layout
        val navHome = findViewById<View>(R.id.navHome)
        val navAnalyze = findViewById<View>(R.id.navAnalyze)
        val navHistory = findViewById<View>(R.id.navHistory)
        val navProfile = findViewById<View>(R.id.navProfile)

        // Set Profile as selected (green background)
        navProfile.setBackgroundResource(R.drawable.nav_tab_selected)
        findViewById<ImageView>(R.id.iconProfile)?.apply {
            setColorFilter(getColor(R.color.color_4_120_87))
        }

        // Home navigation
        navHome?.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        // Analyze navigation
        navAnalyze.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }

        // History navigation
        navHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        // Profile navigation (already here, do nothing)
        navProfile.setOnClickListener {
            // Already on profile
        }
    }

    private fun calculateMetrics() {
        try {
            val age = binding.etAge.text.toString().toIntOrNull() ?: 28
            val height = binding.etHeight.text.toString().toIntOrNull() ?: 175
            val weight = binding.etWeight.text.toString().toDoubleOrNull() ?: 72.5
            val activityLevel = binding.spinnerActivity.selectedItemPosition

            // Calculate BMR (Basal Metabolic Rate) using Mifflin-St Jeor Equation
            val bmr = when (selectedGender) {
                "Male" -> (10 * weight) + (6.25 * height) - (5 * age) + 5
                "Female" -> (10 * weight) + (6.25 * height) - (5 * age) - 161
                else -> (10 * weight) + (6.25 * height) - (5 * age) - 78 // Average
            }

            // Calculate TDEE (Total Daily Energy Expenditure)
            val activityMultiplier = when (activityLevel) {
                0 -> 1.2   // Sedentary
                1 -> 1.375 // Lightly Active
                2 -> 1.55  // Moderately Active
                3 -> 1.725 // Very Active
                else -> 1.375
            }
            val tdee = bmr * activityMultiplier

            // Recommended daily goal (slightly below TDEE for gradual weight loss)
            val dailyGoal = tdee - 190

            // Update UI
            binding.tvBMR.text = String.format("%,d", bmr.toInt())
            binding.tvTDEE.text = String.format("%,d", tdee.toInt())

        } catch (e: Exception) {
            // Use default values if calculation fails
        }
    }
}
