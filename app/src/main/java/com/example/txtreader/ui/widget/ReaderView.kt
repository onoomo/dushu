package com.example.txtreader.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.txtreader.data.ReaderSettings
import com.example.txtreader.reader.TxtReader
import kotlin.math.abs

/**
 * 阅读视图：把 [TxtReader] 当前页的文本按排版参数绘制出来，
 * 并支持点击左右区域翻页、上下滑动调亮度、右滑打开章节。
 */
class ReaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var reader: TxtReader? = null
    var settings: ReaderSettings = ReaderSettings()

    var onPageChanged: (() -> Unit)? = null
    var onTapMenu: (() -> Unit)? = null
    var onBrightnessDelta: ((Float) -> Unit)? = null
    var onOpenChapters: (() -> Unit)? = null

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = settings.textSize }
    private var lines: List<String> = emptyList()
    private var lineHeight = 0f

    private var downX = 0f
    private var downY = 0f
    private var lastY = 0f
    private var isSwiping = false

    fun refresh() {
        val r = reader ?: return
        textPaint.textSize = settings.textSize
        textPaint.color = settings.textColor
        textPaint.typeface = if (settings.typefacePath.isNotBlank()) {
            runCatching { Typeface.createFromFile(settings.typefacePath) }.getOrDefault(Typeface.DEFAULT)
        } else Typeface.DEFAULT

        lineHeight = textPaint.fontSpacing * settings.lineSpacing
        val usableW = (width - settings.marginSpace * 2).coerceAtLeast(1).toFloat()
        lines = wrapText(r.currentPageText(), usableW)
        setBackgroundColor(settings.bgColor)
        invalidate()
        onPageChanged?.invoke()
    }

    private fun wrapText(text: String, maxWidth: Float): List<String> {
        val out = mutableListOf<String>()
        text.split('\n').forEach { para ->
            if (para.isEmpty()) { out += ""; return@forEach }
            val sb = StringBuilder()
            for (ch in para) {
                val candidate = sb.toString() + ch
                if (textPaint.measureText(candidate) + settings.letterSpacing * candidate.length > maxWidth && sb.isNotEmpty()) {
                    out += sb.toString()
                    sb.clear()
                    sb.append(ch)
                } else sb.append(ch)
            }
            if (sb.isNotEmpty()) out += sb.toString()
        }
        return out
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (lines.isEmpty()) return
        var y = settings.marginSpace + textPaint.textSize
        for (line in lines) {
            // 字距：逐字绘制
            if (settings.letterSpacing > 0) {
                var x = settings.marginSpace.toFloat()
                for (ch in line) {
                    canvas.drawText(ch.toString(), x, y, textPaint)
                    x += textPaint.measureText(ch.toString()) + settings.letterSpacing
                }
            } else {
                canvas.drawText(line, settings.marginSpace.toFloat(), y, textPaint)
            }
            y += lineHeight
            if (y > height - settings.marginSpace) break
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x; downY = event.y; lastY = event.y
                isSwiping = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = event.y - lastY
                val dx = event.x - downX
                if (abs(dx) > abs(dy) && dx > 90 && abs(dx) > abs(downY - event.y)) {
                    isSwiping = true
                    onOpenChapters?.invoke()
                } else if (abs(dy) > 4) {
                    isSwiping = true
                    onBrightnessDelta?.invoke(-dy / height * 100)
                }
                lastY = event.y
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!isSwiping) {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (abs(dx) < 12 && abs(dy) < 12) {
                        when {
                            event.x < width * 0.3f -> reader?.prevPage()?.let { if (it) refresh() }
                            event.x > width * 0.7f -> reader?.nextPage()?.let { if (it) refresh() }
                            else -> onTapMenu?.invoke()
                        }
                    }
                }
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
