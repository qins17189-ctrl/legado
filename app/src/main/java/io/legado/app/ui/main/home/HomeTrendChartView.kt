package io.legado.app.ui.main.home

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import io.legado.app.R

/**
 * [HOME-MOD] 阅读趋势柱状图：近 7 天，每天一根圆角柱 + 底部 weekday 单字。
 * 没有数据时只画基线，不造假数据。
 */
class HomeTrendChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var days: List<HomeDayMinutes> = emptyList()

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.home_accent)
    }

    private val baselinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.home_track)
    }

    private val density = context.resources.displayMetrics.density
    private val scaledDensity = context.resources.displayMetrics.scaledDensity

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.home_secondary_text)
        textSize = 12f * scaledDensity
        textAlign = Paint.Align.CENTER
    }

    private val barRect = RectF()

    fun setData(days: List<HomeDayMinutes>) {
        this.days = days
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val labelHeight = 20f * density
        val chartHeight = h - labelHeight
        val count = maxOf(days.size, 1)
        val slotWidth = w / count
        val barWidth = minOf(slotWidth * 0.52f, 26f * density)
        val baselineY = chartHeight - 3f * density
        // 基线
        barRect.set(0f, baselineY, w, baselineY + 1.5f * density)
        canvas.drawRoundRect(barRect, density, density, baselinePaint)
        val maxMinutes = (days.maxOfOrNull { it.minutes } ?: 0L).coerceAtLeast(1L)
        days.forEachIndexed { index, day ->
            val centerX = slotWidth * index + slotWidth / 2f
            val ratio = day.minutes.toFloat() / maxMinutes.toFloat()
            val barHeight = (chartHeight - 10f * density) * ratio
            if (barHeight > 2f * density) {
                barRect.set(
                    centerX - barWidth / 2f,
                    baselineY - barHeight,
                    centerX + barWidth / 2f,
                    baselineY
                )
                canvas.drawRoundRect(barRect, barWidth / 2f, barWidth / 2f, barPaint)
            }
            canvas.drawText(
                day.label,
                centerX,
                h - 3f * density,
                labelPaint
            )
        }
    }
}
