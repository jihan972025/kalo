package com.kalo.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.kalo.R
import kotlin.math.roundToInt

class WeeklyBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var weeklyCalories = IntArray(7) { 0 }
    private var maxCalories = 3000
    private var currentDayIndex = -1
    private var onDayClickListener: ((dayIndex: Int) -> Unit)? = null

    private val barPaintNormal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        alpha = (255 * 0.6).toInt()
    }

    private val barPaintCurrent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        alpha = (255 * 1.0).toInt()
    }

    fun setData(dailyData: IntArray, currentDay: Int) {
        weeklyCalories = dailyData.copyOf()
        currentDayIndex = currentDay
        maxCalories = dailyData.maxOrNull()?.coerceAtLeast(1000) ?: 3000
        invalidate()
    }

    fun setOnDayClickListener(listener: (dayIndex: Int) -> Unit) {
        onDayClickListener = listener
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val chartWidth = width - paddingStart - paddingEnd.toFloat()
            val barWidth = chartWidth / 7f
            val touchX = event.x - paddingStart

            if (touchX >= 0 && touchX < chartWidth) {
                val dayIndex = (touchX / barWidth).toInt().coerceIn(0, 6)
                onDayClickListener?.invoke(dayIndex)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val chartHeight = height - paddingBottom.toFloat()
        val chartWidth = width - paddingStart - paddingEnd.toFloat()
        val barWidth = chartWidth / 7f
        val barSpacing = 4f

        for (i in weeklyCalories.indices) {
            val calories = weeklyCalories[i]
            if (calories == 0) continue

            val barHeight = (calories.toFloat() / maxCalories * chartHeight).coerceAtMost(chartHeight)
            val x = paddingStart + i * barWidth
            val y = height - paddingBottom - barHeight

            // Use highlighted paint for current day
            val barPaint = if (i == currentDayIndex) barPaintCurrent else barPaintNormal

            canvas.drawRoundRect(
                x + barSpacing,
                y,
                x + barWidth - barSpacing,
                height - paddingBottom.toFloat(),
                8f,
                8f,
                barPaint
            )
        }
    }
}
