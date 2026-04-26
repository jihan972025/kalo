package com.kalo.ui

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.kalo.R
import com.kalo.databinding.OnboardingPage1Binding
import com.kalo.databinding.OnboardingPage2Binding
import com.kalo.databinding.OnboardingPage3Binding
import com.kalo.databinding.OnboardingPage4Binding
import com.kalo.utils.LocaleHelper

class OnboardingPagerAdapter(private val activity: OnboardingActivity) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val PAGE_1 = 0
        private const val PAGE_2 = 1
        private const val PAGE_3 = 2
        private const val PAGE_4 = 3
    }

    private var selectedLanguageCode = "en"
    private var page2ViewHolder: Page2ViewHolder? = null
    private var page3ViewHolder: Page3ViewHolder? = null
    private var page4ViewHolder: Page4ViewHolder? = null

    override fun getItemCount(): Int = 4

    override fun getItemViewType(position: Int): Int = position

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            PAGE_1 -> Page1ViewHolder(OnboardingPage1Binding.inflate(inflater, parent, false), this)
            PAGE_2 -> {
                val holder = Page2ViewHolder(OnboardingPage2Binding.inflate(inflater, parent, false))
                page2ViewHolder = holder
                holder
            }
            PAGE_3 -> {
                val holder = Page3ViewHolder(OnboardingPage3Binding.inflate(inflater, parent, false))
                page3ViewHolder = holder
                holder
            }
            PAGE_4 -> {
                val holder = Page4ViewHolder(OnboardingPage4Binding.inflate(inflater, parent, false))
                page4ViewHolder = holder
                holder
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is Page1ViewHolder -> holder.bind()
            is Page4ViewHolder -> holder.bind()
        }
    }

    fun getSelectedLanguageCode(): String = selectedLanguageCode

    fun saveCurrentPageData() {
        page2ViewHolder?.saveData()
        page3ViewHolder?.saveData()
    }

    fun refreshPage4() {
        page4ViewHolder?.bind()
    }

    class Page1ViewHolder(
        private val binding: OnboardingPage1Binding,
        private val adapter: OnboardingPagerAdapter
    ) : RecyclerView.ViewHolder(binding.root) {

        private val languageCards = mapOf(
            "en" to binding.cardEnglish,
            "ko" to binding.cardKorean,
            "ja" to binding.cardJapanese,
            "zh" to binding.cardChinese,
            "es" to binding.cardSpanish,
            "fr" to binding.cardFrench,
            "de" to binding.cardGerman,
            "vi" to binding.cardVietnamese,
            "th" to binding.cardThai,
            "pt" to binding.cardPortuguese
        )

        fun bind() {
            // Load saved language and update UI
            val savedLanguage = LocaleHelper.getLanguage(binding.root.context)
            adapter.selectedLanguageCode = savedLanguage
            updateLanguageUI(savedLanguage)

            // Setup click listeners
            languageCards.forEach { (code, card) ->
                card.setOnClickListener {
                    selectLanguage(code)
                }
            }
        }

        private fun updateLanguageUI(languageCode: String) {
            val context = binding.root.context
            val primaryColor = ContextCompat.getColor(context, R.color.primary)
            val transparentColor = ContextCompat.getColor(context, android.R.color.transparent)

            // Update all cards
            languageCards.forEach { (code, card) ->
                if (code == languageCode) {
                    // Selected card
                    card.strokeColor = primaryColor
                    card.strokeWidth = 2.dpToPx()

                    // Update check icon
                    val checkIcon = card.findViewById<ImageView>(getCheckIconId(code))
                    checkIcon?.setImageResource(R.drawable.ic_check_circle)
                } else {
                    // Unselected card
                    card.strokeColor = transparentColor
                    card.strokeWidth = 0

                    // Update check icon
                    val checkIcon = card.findViewById<ImageView>(getCheckIconId(code))
                    checkIcon?.setImageResource(R.drawable.ic_radio_unchecked)
                }
            }
        }

        private fun selectLanguage(languageCode: String) {
            adapter.selectedLanguageCode = languageCode

            // Update UI
            updateLanguageUI(languageCode)

            // Update language and recreate adapter to apply changes immediately
            // (updateLanguage will save the preference internally)
            adapter.activity.updateLanguage(languageCode)
        }

        private fun getCheckIconId(languageCode: String): Int {
            return when (languageCode) {
                "en" -> R.id.iconCheckEnglish
                "ko" -> R.id.iconCheckKorean
                "ja" -> R.id.iconCheckJapanese
                "zh" -> R.id.iconCheckChinese
                "es" -> R.id.iconCheckSpanish
                "fr" -> R.id.iconCheckFrench
                "de" -> R.id.iconCheckGerman
                "vi" -> R.id.iconCheckVietnamese
                "th" -> R.id.iconCheckThai
                "pt" -> R.id.iconCheckPortuguese
                else -> R.id.iconCheckEnglish
            }
        }

        private fun Int.dpToPx(): Int {
            val density = binding.root.context.resources.displayMetrics.density
            return (this * density).toInt()
        }
    }

    class Page2ViewHolder(private val binding: OnboardingPage2Binding) : RecyclerView.ViewHolder(binding.root) {
        private var selectedGender = "female"  // Default to female as shown in layout

        init {
            setupGenderSelection()
            setupInputListeners()
        }

        private fun setupGenderSelection() {
            val context = binding.root.context
            val primaryColor = ContextCompat.getColor(context, R.color.primary)
            val transparentColor = ContextCompat.getColor(context, android.R.color.transparent)

            binding.cardMale.setOnClickListener {
                selectGender("male", binding.cardMale, primaryColor, transparentColor)
            }

            binding.cardFemale.setOnClickListener {
                selectGender("female", binding.cardFemale, primaryColor, transparentColor)
            }

            binding.cardOther.setOnClickListener {
                selectGender("other", binding.cardOther, primaryColor, transparentColor)
            }
        }

        private fun selectGender(gender: String, selectedCard: MaterialCardView, primaryColor: Int, transparentColor: Int) {
            selectedGender = gender

            // Update all cards
            listOf(binding.cardMale, binding.cardFemale, binding.cardOther).forEach { card ->
                if (card == selectedCard) {
                    card.strokeColor = primaryColor
                    card.strokeWidth = 2.dpToPx()
                    card.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, android.R.color.white))
                } else {
                    card.strokeColor = transparentColor
                    card.strokeWidth = 0
                    card.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, R.color.surface_container_low))
                }
            }

            saveData()
        }

        private fun setupInputListeners() {
            binding.inputAge.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) saveData()
            }

            binding.inputHeight.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) saveData()
            }

            binding.inputWeight.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) saveData()
            }
        }

        internal fun saveData() {
            val context = binding.root.context
            val prefs = context.getSharedPreferences("kalo_prefs", android.content.Context.MODE_PRIVATE)

            val age = binding.inputAge.text.toString().toIntOrNull() ?: 0
            val height = binding.inputHeight.text.toString().toIntOrNull() ?: 0
            val weight = binding.inputWeight.text.toString().toDoubleOrNull() ?: 0.0

            prefs.edit().apply {
                // Save gender in both formats
                putString("user_gender", selectedGender)
                putString("gender", selectedGender.replaceFirstChar { it.uppercase() })

                // Save age in both formats
                putInt("user_age", age)
                putString("age", age.toString())

                // Save height in both formats
                putInt("user_height", height)
                putString("height", height.toString())

                // Save weight in both formats
                putString("weight", weight.toString())
                putInt("user_weight", weight.toInt())

                apply()
            }
        }

        private fun Int.dpToPx(): Int {
            val density = binding.root.context.resources.displayMetrics.density
            return (this * density).toInt()
        }
    }

    class Page3ViewHolder(private val binding: OnboardingPage3Binding) : RecyclerView.ViewHolder(binding.root) {
        private var selectedActivityLevel = 1 // Default: Lightly Active

        init {
            setupActivitySelection()
        }

        private fun setupActivitySelection() {
            val cards = listOf(
                Pair(0, binding.cardSedentary),
                Pair(1, binding.cardLightlyActive),
                Pair(2, binding.cardModeratelyActive),
                Pair(3, binding.cardVeryActive)
            )

            cards.forEach { (level, card) ->
                card.setOnClickListener {
                    selectActivityLevel(level)
                }
            }

            // Load saved activity level
            val prefs = binding.root.context.getSharedPreferences("kalo_prefs", android.content.Context.MODE_PRIVATE)
            selectedActivityLevel = prefs.getInt("activityLevel", 1)
            updateActivityUI(selectedActivityLevel)
        }

        private fun selectActivityLevel(level: Int) {
            selectedActivityLevel = level
            updateActivityUI(level)
            saveData()
        }

        private fun updateActivityUI(level: Int) {
            val context = binding.root.context
            val primaryColor = ContextCompat.getColor(context, R.color.primary)
            val transparentColor = ContextCompat.getColor(context, android.R.color.transparent)
            val surfaceColorStateList = ContextCompat.getColorStateList(context, R.color.surface_container_low)

            // Reset all cards
            listOf(
                binding.cardSedentary to binding.iconCheckSedentary,
                binding.cardLightlyActive to binding.iconCheckLightlyActive,
                binding.cardModeratelyActive to binding.iconCheckModerate,
                binding.cardVeryActive to binding.iconCheckVeryActive
            ).forEach { (card, icon) ->
                card.strokeColor = transparentColor
                card.strokeWidth = 0
                card.setCardBackgroundColor(surfaceColorStateList)
                icon.alpha = 0f
            }

            // Highlight selected
            when (level) {
                0 -> {
                    binding.cardSedentary.strokeColor = primaryColor
                    binding.cardSedentary.strokeWidth = 2.dpToPx()
                    binding.iconCheckSedentary.alpha = 1f
                }
                1 -> {
                    binding.cardLightlyActive.strokeColor = primaryColor
                    binding.cardLightlyActive.strokeWidth = 2.dpToPx()
                    binding.iconCheckLightlyActive.alpha = 1f
                }
                2 -> {
                    binding.cardModeratelyActive.strokeColor = primaryColor
                    binding.cardModeratelyActive.strokeWidth = 2.dpToPx()
                    binding.iconCheckModerate.alpha = 1f
                }
                3 -> {
                    binding.cardVeryActive.strokeColor = primaryColor
                    binding.cardVeryActive.strokeWidth = 2.dpToPx()
                    binding.iconCheckVeryActive.alpha = 1f
                }
            }
        }

        internal fun saveData() {
            val context = binding.root.context
            val prefs = context.getSharedPreferences("kalo_prefs", android.content.Context.MODE_PRIVATE)

            prefs.edit().apply {
                putInt("activityLevel", selectedActivityLevel)
                apply()
            }
        }

        private fun Int.dpToPx(): Int {
            val density = binding.root.context.resources.displayMetrics.density
            return (this * density).toInt()
        }
    }

    class Page4ViewHolder(private val binding: OnboardingPage4Binding) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {
            calculateAndDisplayMetrics()
        }

        private fun calculateAndDisplayMetrics() {
            val context = binding.root.context
            val prefs = context.getSharedPreferences("kalo_prefs", android.content.Context.MODE_PRIVATE)

            // Get saved data from pages 2 and 3
            val gender = prefs.getString("user_gender", "female") ?: "female"
            val age = prefs.getInt("user_age", 28)
            val height = prefs.getInt("user_height", 175)
            val weight = prefs.getInt("user_weight", 72)
            val activityLevel = prefs.getInt("activityLevel", 1)

            // Calculate BMR (same formula as ProfileActivity)
            val bmr = when (gender) {
                "male" -> (10 * weight) + (6.25 * height) - (5 * age) + 5
                "female" -> (10 * weight) + (6.25 * height) - (5 * age) - 161
                else -> (10 * weight) + (6.25 * height) - (5 * age) - 78
            }

            // Calculate TDEE
            val activityMultiplier = when (activityLevel) {
                0 -> 1.2   // Sedentary
                1 -> 1.375 // Lightly Active
                2 -> 1.55  // Moderately Active
                3 -> 1.725 // Very Active
                else -> 1.375
            }
            val tdee = bmr * activityMultiplier

            // Daily goal (TDEE - 190 for gradual weight loss)
            val dailyGoal = (tdee - 190).toInt()

            // Calculate macros
            // Protein: 30% of calories, 1g protein = 4 calories
            val proteinCalories = dailyGoal * 0.30
            val proteinGrams = (proteinCalories / 4).toInt()

            // Carbs: 45% of calories, 1g carbs = 4 calories
            val carbsCalories = dailyGoal * 0.45
            val carbsGrams = (carbsCalories / 4).toInt()

            // Fat: 25% of calories, 1g fat = 9 calories
            val fatCalories = dailyGoal * 0.25
            val fatGrams = (fatCalories / 9).toInt()

            // Update UI
            binding.tvDailyGoal.text = String.format("%,d", dailyGoal)
            binding.tvProtein.text = "${proteinGrams}g"
            binding.tvCarbs.text = "${carbsGrams}g"
            binding.tvFat.text = "${fatGrams}g"

            // Save daily goal to preferences
            prefs.edit().apply {
                putInt("dailyGoal", dailyGoal)
                apply()
            }
        }
    }
}
