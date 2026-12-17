package io.legado.app.ui.main.home

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import io.legado.app.R
import kotlin.math.min

/**
 * [HOME-MOD] 今日目标圆环：270° 圆弧轨道 + 蓝色进度弧。
 * 中间文字由布局里的 TextView 叠加显示，本 View 只画弧。
 */
class HomeGoalRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    /** 进度 0..1 */
    var progress: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val strokeWidthPx = 14f * context.resources.displayMetrics.density

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.home_track)
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.home_accent)
    }

    private val arcRect = RectF()

    // 圆弧从左上 135° 开始，扫过 270°（缺口朝下，和录屏一致）
    private val startAngle = 135f
    private val sweepAngle = 270f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return
        val stroke = trackPaint.strokeWidth
        val inset = stroke / 2f + 4f
        arcRect.set(inset, inset, size - inset, size - inset)
        canvas.drawArc(arcRect, startAngle, sweepAngle, false, trackPaint)
        if (progress > 0f) {
            canvas.drawArc(arcRect, startAngle, sweepAngle * progress, false, progressPaint)
        }
    }
}
