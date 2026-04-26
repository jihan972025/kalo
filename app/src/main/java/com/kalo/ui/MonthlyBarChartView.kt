package com.kalo.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.kalo.R
import kotlin.math.roundToInt

class MonthlyBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var dailyCalories = IntArray(30) { 0 }
    private var maxCalories = 3000
    private var targetCalories = 2000

    private val barPaintLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        alpha = (255 * 0.3).toInt()
    }

    private val barPaintMedium = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        alpha = (255 * 0.6).toInt()
    }

    private val barPaintDark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        alpha = (255 * 0.9).toInt()
    }

    fun setData(dailyData: IntArray, target: Int) {
        dailyCalories = dailyData.copyOf()
        targetCalories = target
        maxCalories = dailyData.maxOrNull()?.coerceAtLeast(target + 500) ?: 3000
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val chartHeight = height - paddingBottom.toFloat()
        val chartWidth = width - paddingStart - paddingEnd.toFloat()
        val barWidth = chartWidth / 30f
        val barSpacing = 2f

        for (i in dailyCalories.indices) {
            val calories = dailyCalories[i]
            if (calories == 0) continue

            val barHeight = (calories.toFloat() / maxCalories * chartHeight).coerceAtMost(chartHeight)
            val x = paddingStart + i * barWidth
            val y = height - paddingBottom - barHeight

            // Choose paint based on calorie level
            val barPaint = when {
                calories >= targetCalories * 1.2 -> barPaintDark
                calories >= targetCalories * 0.9 -> barPaintMedium
                else -> barPaintLight
            }

            canvas.drawRoundRect(
                x + barSpacing,
                y,
                x + barWidth - barSpacing,
                height - paddingBottom.toFloat(),
                4f,
                4f,
                barPaint
            )
        }
    }
}
