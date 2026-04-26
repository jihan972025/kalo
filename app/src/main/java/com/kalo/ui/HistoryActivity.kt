package com.kalo.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import android.widget.TextView
import android.widget.ProgressBar
import com.kalo.R
import com.kalo.databinding.ActivityHistoryBinding
import com.kalo.util.FoodDatabase
import java.util.Calendar
import kotlin.math.roundToInt

class HistoryActivity : BaseActivity() {
    private lateinit var binding: ActivityHistoryBinding
    private var selectedTab = "daily"
    private lateinit var dailyView: View
    private lateinit var weeklyView: View
    private lateinit var monthlyView: View
    private lateinit var foodDatabase: FoodDatabase
    private var selectedDailyDate: Long? = null // Store selected date for daily view

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize database
        foodDatabase = FoodDatabase(this)

        // Initialize view references
        dailyView = findViewById(R.id.dailyView)
        weeklyView = findViewById(R.id.weeklyView)
        monthlyView = findViewById(R.id.monthlyView)

        setupTabButtons()
        setupBottomNavigation()
        loadHistoryData()
    }

    private fun setupTabButtons() {
        binding.btnDaily.setOnClickListener {
            selectTab("daily")
        }

        binding.btnWeekly.setOnClickListener {
            selectTab("weekly")
        }

        binding.btnMonthly.setOnClickListener {
            selectTab("monthly")
        }

        binding.btnEditGoal.setOnClickListener {
            // Navigate to Profile to edit goal
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }

    private fun selectTab(tab: String) {
        selectedTab = tab

        // Reset all buttons
        binding.btnDaily.apply {
            backgroundTintList = getColorStateList(android.R.color.transparent)
            setTextColor(getColor(R.color.on_surface_variant))
            elevation = 0f
        }
        binding.btnWeekly.apply {
            backgroundTintList = getColorStateList(android.R.color.transparent)
            setTextColor(getColor(R.color.on_surface_variant))
            elevation = 0f
        }
        binding.btnMonthly.apply {
            backgroundTintList = getColorStateList(android.R.color.transparent)
            setTextColor(getColor(R.color.on_surface_variant))
            elevation = 0f
        }

        // Update visibility of views
        dailyView.visibility = View.GONE
        weeklyView.visibility = View.GONE
        monthlyView.visibility = View.GONE

        // Highlight selected button and show appropriate view
        when (tab) {
            "daily" -> {
                binding.btnDaily.apply {
                    backgroundTintList = getColorStateList(R.color.surface_container_lowest)
                    setTextColor(getColor(R.color.primary))
                    elevation = 2f
                }
                dailyView.visibility = View.VISIBLE
            }
            "weekly" -> {
                binding.btnWeekly.apply {
                    backgroundTintList = getColorStateList(R.color.surface_container_lowest)
                    setTextColor(getColor(R.color.primary))
                    elevation = 2f
                }
                weeklyView.visibility = View.VISIBLE
            }
            "monthly" -> {
                binding.btnMonthly.apply {
                    backgroundTintList = getColorStateList(R.color.surface_container_lowest)
                    setTextColor(getColor(R.color.primary))
                    elevation = 2f
                }
                monthlyView.visibility = View.VISIBLE
            }
        }

        loadHistoryData()
    }

    private fun setupBottomNavigation() {
        // Home navigation
        binding.navHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        // Analyze navigation
        binding.navAnalyze.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        // History - current page (do nothing)
        binding.navHistory.setOnClickListener {
            // Already on History
        }

        // Profile navigation
        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun loadHistoryData() {
        val sharedPref = getSharedPreferences("KaloPrefs", Context.MODE_PRIVATE)
        val dailyGoal = sharedPref.getInt("dailyGoal", 2150)

        when (selectedTab) {
            "daily" -> loadDailyData(dailyGoal)
            "weekly" -> loadWeeklyData(dailyGoal)
            "monthly" -> loadMonthlyData(dailyGoal)
        }
    }

    private fun loadDailyData(dailyGoal: Int) {
        val calendar = Calendar.getInstance()

        // If a specific date is selected, use it; otherwise use today
        selectedDailyDate?.let {
            calendar.timeInMillis = it
        }

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        // Calculate end of day
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        val stats = foodDatabase.getDailyStats(startOfDay, endOfDay)
        val consumed = stats.totalCalories
        val burned = 0 // TODO: Add exercise tracking
        val remaining = dailyGoal - consumed + burned

        // Update UI
        dailyView.findViewById<TextView>(R.id.tvCaloriesLeft)?.text = String.format("%,d", remaining)
        dailyView.findViewById<TextView>(R.id.tvConsumed)?.text = String.format("%,d", consumed)
        dailyView.findViewById<TextView>(R.id.tvGoal)?.text = String.format("%,d", dailyGoal)
        dailyView.findViewById<TextView>(R.id.tvBurned)?.text = burned.toString()
        dailyView.findViewById<TextView>(R.id.tvGoalValue)?.text = String.format("%,d kcal", dailyGoal)

        // Update progress
        val progress = if (dailyGoal > 0) ((consumed.toFloat() / dailyGoal.toFloat()) * 100).toInt() else 0
        val progressRing = dailyView.findViewById<ProgressBar>(R.id.progressRing)
        val progressGoal = dailyView.findViewById<ProgressBar>(R.id.progressGoal)

        progressRing?.progress = progress.coerceIn(0, 100)
        progressGoal?.progress = progress.coerceIn(0, 100)

        // Change color to orange if over goal
        if (consumed > dailyGoal) {
            progressRing?.progressTintList = getColorStateList(R.color.warning)
            progressGoal?.progressTintList = getColorStateList(R.color.warning)
        } else {
            progressRing?.progressTintList = getColorStateList(R.color.primary)
            progressGoal?.progressTintList = getColorStateList(R.color.primary)
        }

        // Update status chip
        val chipStatus = dailyView.findViewById<com.google.android.material.chip.Chip>(R.id.chipDailyStatus)
        chipStatus?.apply {
            val percentOfGoal = if (dailyGoal > 0) (consumed.toFloat() / dailyGoal.toFloat() * 100) else 0f

            when {
                percentOfGoal <= 90 -> {
                    text = getString(R.string.below_goal)
                    chipBackgroundColor = getColorStateList(R.color.tertiary_container)
                    setTextColor(getColor(android.R.color.white))
                    setChipIconResource(R.drawable.ic_trending_down)
                }
                percentOfGoal in 90.0..110.0 -> {
                    text = getString(R.string.within_goal)
                    chipBackgroundColor = getColorStateList(R.color.secondary_container)
                    setChipIconResource(R.drawable.ic_check)
                }
                else -> {
                    text = getString(R.string.over_goal)
                    chipBackgroundColor = getColorStateList(R.color.error_container)
                    setChipIconResource(R.drawable.ic_trending_up)
                }
            }
        }

        // Load today's meals
        loadTodaysMeals(startOfDay)
    }

    private fun loadWeeklyData(dailyGoal: Int) {
        val calendar = Calendar.getInstance()
        val currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfWeek = calendar.timeInMillis

        val entries = foodDatabase.getEntriesBetween(startOfWeek, System.currentTimeMillis())

        // Calculate daily averages for each day of the week
        val dailyTotals = mutableMapOf<Int, Int>()
        entries.forEach { entry ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = entry.timestamp
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            dailyTotals[dayOfWeek] = (dailyTotals[dayOfWeek] ?: 0) + entry.calories
        }

        // Calculate weekly average
        val totalCalories = entries.sumOf { it.calories }
        val avgDaily = if (entries.isNotEmpty()) totalCalories / 7 else 0

        // Prepare data for weekly bar chart (Sunday to Saturday)
        val weeklyCaloriesArray = IntArray(7) { index ->
            val dayOfWeek = when (index) {
                0 -> Calendar.SUNDAY
                1 -> Calendar.MONDAY
                2 -> Calendar.TUESDAY
                3 -> Calendar.WEDNESDAY
                4 -> Calendar.THURSDAY
                5 -> Calendar.FRIDAY
                6 -> Calendar.SATURDAY
                else -> Calendar.SUNDAY
            }
            dailyTotals[dayOfWeek] ?: 0
        }

        // Find current day index for highlighting (0=Sunday, 1=Monday, etc.)
        val currentDayIndex = when (currentDayOfWeek) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> -1
        }

        // Update weekly bar chart
        val weeklyBarChart = weeklyView.findViewById<WeeklyBarChartView>(R.id.weeklyBarChart)
        weeklyBarChart?.apply {
            setData(weeklyCaloriesArray, currentDayIndex)

            // Set click listener to navigate to daily view for clicked day
            setOnDayClickListener { dayIndex ->
                // Calculate the date for the clicked day
                val clickedDateCalendar = Calendar.getInstance()
                clickedDateCalendar.set(Calendar.DAY_OF_WEEK, clickedDateCalendar.firstDayOfWeek)
                clickedDateCalendar.set(Calendar.HOUR_OF_DAY, 0)
                clickedDateCalendar.set(Calendar.MINUTE, 0)
                clickedDateCalendar.set(Calendar.SECOND, 0)
                clickedDateCalendar.set(Calendar.MILLISECOND, 0)

                // Add dayIndex days to get to the clicked day
                clickedDateCalendar.add(Calendar.DAY_OF_WEEK, dayIndex)

                // Store the selected date
                selectedDailyDate = clickedDateCalendar.timeInMillis

                // Switch to daily tab (this will trigger loadDailyData with the selected date)
                selectTab("daily")
            }
        }

        // Highlight current day label
        val dayLabels = listOf(
            R.id.tvLabelSun, R.id.tvLabelMon, R.id.tvLabelTue,
            R.id.tvLabelWed, R.id.tvLabelThu, R.id.tvLabelFri, R.id.tvLabelSat
        )
        dayLabels.forEachIndexed { index, labelId ->
            weeklyView.findViewById<TextView>(labelId)?.apply {
                if (index == currentDayIndex) {
                    setTextColor(getColor(R.color.primary))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                } else {
                    setTextColor(getColor(R.color.on_surface_variant))
                    setTypeface(null, android.graphics.Typeface.NORMAL)
                }
            }
        }

        // Update weekly stats
        weeklyView.findViewById<TextView>(R.id.tvWeeklyAvg)?.text = String.format("%,d", avgDaily)

        // Find peak day
        val peakDay = dailyTotals.maxByOrNull { it.value }
        val peakDayName = when (peakDay?.key) {
            Calendar.SUNDAY -> getString(R.string.sun)
            Calendar.MONDAY -> getString(R.string.mon)
            Calendar.TUESDAY -> getString(R.string.tue)
            Calendar.WEDNESDAY -> getString(R.string.wed)
            Calendar.THURSDAY -> getString(R.string.thu)
            Calendar.FRIDAY -> getString(R.string.fri)
            Calendar.SATURDAY -> getString(R.string.sat)
            else -> "-"
        }
        weeklyView.findViewById<TextView>(R.id.tvPeakDayValue)?.text = peakDayName

        // Calculate nutrient totals
        val totalProtein = entries.sumOf { it.protein }
        val totalCarbs = entries.sumOf { it.carbs }
        val totalFat = entries.sumOf { it.fat }

        weeklyView.findViewById<TextView>(R.id.tvProteinWeekly)?.text = "${totalProtein}g"
        weeklyView.findViewById<TextView>(R.id.tvCarbsWeekly)?.text = "${totalCarbs}g"
        weeklyView.findViewById<TextView>(R.id.tvFatWeekly)?.text = "${totalFat}g"
    }

    private fun loadMonthlyData(dailyGoal: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis

        // Get current month entries
        val entries = foodDatabase.getEntriesBetween(startOfMonth, System.currentTimeMillis())

        val totalCalories = entries.sumOf { it.calories }
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val avgDaily = if (entries.isNotEmpty()) totalCalories / daysInMonth else 0

        // Get last month data for comparison
        val lastMonthCalendar = Calendar.getInstance()
        lastMonthCalendar.add(Calendar.MONTH, -1)
        lastMonthCalendar.set(Calendar.DAY_OF_MONTH, 1)
        lastMonthCalendar.set(Calendar.HOUR_OF_DAY, 0)
        lastMonthCalendar.set(Calendar.MINUTE, 0)
        lastMonthCalendar.set(Calendar.SECOND, 0)
        lastMonthCalendar.set(Calendar.MILLISECOND, 0)
        val startOfLastMonth = lastMonthCalendar.timeInMillis

        val lastMonthCalendarEnd = Calendar.getInstance()
        lastMonthCalendarEnd.add(Calendar.MONTH, -1)
        lastMonthCalendarEnd.set(Calendar.DAY_OF_MONTH, lastMonthCalendarEnd.getActualMaximum(Calendar.DAY_OF_MONTH))
        lastMonthCalendarEnd.set(Calendar.HOUR_OF_DAY, 23)
        lastMonthCalendarEnd.set(Calendar.MINUTE, 59)
        lastMonthCalendarEnd.set(Calendar.SECOND, 59)
        val endOfLastMonth = lastMonthCalendarEnd.timeInMillis

        val lastMonthEntries = foodDatabase.getEntriesBetween(startOfLastMonth, endOfLastMonth)
        val lastMonthTotal = lastMonthEntries.sumOf { it.calories }
        val lastMonthDays = lastMonthCalendarEnd.getActualMaximum(Calendar.DAY_OF_MONTH)
        val lastMonthAvg = if (lastMonthEntries.isNotEmpty()) lastMonthTotal / lastMonthDays else 0

        // Calculate trend percentage
        val trendPercentage = if (lastMonthAvg > 0) {
            ((avgDaily - lastMonthAvg).toFloat() / lastMonthAvg * 100).roundToInt()
        } else {
            0
        }

        // Calculate goal adherence
        val dailyTotals = mutableMapOf<Int, Int>()
        entries.forEach { entry ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = entry.timestamp
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            dailyTotals[dayOfMonth] = (dailyTotals[dayOfMonth] ?: 0) + entry.calories
        }

        val daysWithinGoal = dailyTotals.count { it.value <= dailyGoal }
        val adherenceRate = if (dailyTotals.isNotEmpty())
            (daysWithinGoal.toFloat() / dailyTotals.size * 100).roundToInt()
        else 0

        // Prepare data for bar chart (30 days)
        val dailyCaloriesArray = IntArray(30) { day ->
            dailyTotals[day + 1] ?: 0
        }

        // Update monthly bar chart
        monthlyView.findViewById<MonthlyBarChartView>(R.id.monthlyBarChart)?.setData(
            dailyCaloriesArray,
            dailyGoal
        )

        // Update target line
        monthlyView.findViewById<TextView>(R.id.tvTargetLine)?.text =
            getString(R.string.target) + ": " + String.format("%,d", dailyGoal)

        // Update trend chip
        val chipTrend = monthlyView.findViewById<com.google.android.material.chip.Chip>(R.id.chipTrend)
        chipTrend?.apply {
            val trendText = if (trendPercentage > 0) {
                "+$trendPercentage% ${getString(R.string.vs_last_month)}"
            } else if (trendPercentage < 0) {
                "$trendPercentage% ${getString(R.string.vs_last_month)}"
            } else {
                "0% ${getString(R.string.vs_last_month)}"
            }
            text = trendText

            // Change color based on trend direction
            if (trendPercentage > 0) {
                chipBackgroundColor = getColorStateList(R.color.error_container)
                chipIcon = getDrawable(android.R.drawable.arrow_up_float)
            } else if (trendPercentage < 0) {
                chipBackgroundColor = getColorStateList(R.color.secondary_container)
                chipIcon = getDrawable(android.R.drawable.arrow_down_float)
            } else {
                chipBackgroundColor = getColorStateList(R.color.surface_container_highest)
                chipIcon = null
            }
        }

        // Update monthly stats
        monthlyView.findViewById<TextView>(R.id.tvMonthlyAvg)?.text = String.format("%,d", avgDaily)
        monthlyView.findViewById<TextView>(R.id.tvGoalAdherence)?.text = "$adherenceRate%"
        monthlyView.findViewById<TextView>(R.id.tvAvgDailyMonthly)?.text = String.format("%,d kcal", avgDaily)
        monthlyView.findViewById<TextView>(R.id.tvTotalMonthly)?.text = String.format("%,d kcal", totalCalories)

        // Find highest and lowest days
        val highestDay = dailyTotals.maxByOrNull { it.value }
        val lowestDay = dailyTotals.minByOrNull { it.value }

        monthlyView.findViewById<TextView>(R.id.tvHighestDayValue)?.text = highestDay?.let {
            String.format("%,d kcal", it.value)
        } ?: "-"
        monthlyView.findViewById<TextView>(R.id.tvLowestDayValue)?.text = lowestDay?.let {
            String.format("%,d kcal", it.value)
        } ?: "-"
    }

    private fun loadTodaysMeals(startOfDay: Long) {
        val entries = foodDatabase.getEntriesBetween(startOfDay, System.currentTimeMillis())

        // Group entries by meal time
        val mealsAdapter = TodayMealsAdapter(entries)
        val recyclerView = dailyView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvMeals)
        recyclerView?.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@HistoryActivity)
            adapter = mealsAdapter
        }
    }
}
