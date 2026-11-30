package com.example.txtreader.ui.widget

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.example.txtreader.data.ReaderSettings
import com.example.txtreader.reader.TxtReader
import kotlin.math.abs

/**
 * 阅读视图：把 [TxtReader] 文本按排版参数绘制，支持多种翻页模式：
 * 覆盖(0)、仿真(1)、滑动(2)、滚动(3)。支持点击/拖动翻页、垂直调亮度、右滑章节。
 */
class ReaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        const val MODE_COVER = 0
        const val MODE_SIMULATION = 1
        const val MODE_SLIDE = 2
        const val MODE_SCROLL = 3
    }

    var reader: TxtReader? = null
    var settings: ReaderSettings = ReaderSettings()

    var onPageChanged: (() -> Unit)? = null
    var onTapMenu: (() -> Unit)? = null
    var onBrightnessDelta: ((Float) -> Unit)? = null
    var onOpenChapters: (() -> Unit)? = null

    private data class PageLines(val lines: List<String>, val starts: Set<Int>)

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = settings.textSize }
    private var curPage = PageLines(emptyList(), emptySet())
    private var prevPage = PageLines(emptyList(), emptySet())
    private var nextPage = PageLines(emptyList(), emptySet())
    private var lineHeight = 0f
    private var paragraphGap = 0f

    private var downX = 0f
    private var downY = 0f
    private var lastY = 0f
    private var isSwiping = false
    private var draggingHoriz = false

    private var animator: ValueAnimator? = null
    private var animProgress = 0f
    private var animDir = 0
    private var animating = false
    private var neighborPrepared = false

    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun refresh() {
        val r = reader ?: return
        applyPaint()
        lineHeight = textPaint.fontSpacing * settings.lineSpacing
        paragraphGap = settings.paragraphSpacing.toFloat()

        val idx = r.getPageIndex()
        curPage = wrapText(r.currentPageText())
        prevPage = if (idx > 0) wrapText(r.pageText(idx - 1)) else PageLines(emptyList(), emptySet())
        nextPage = if (idx < r.pageCount - 1) wrapText(r.pageText(idx + 1)) else PageLines(emptyList(), emptySet())

        setBackgroundColor(settings.bgColor)
        cancelAnim()
        neighborPrepared = true
        invalidate()
        onPageChanged?.invoke()
    }

    private fun applyPaint() {
        textPaint.textSize = settings.textSize
        textPaint.color = settings.textColor
        textPaint.isFakeBoldText = settings.textBold
        textPaint.typeface = if (settings.typefacePath.isNotBlank()) {
            runCatching { Typeface.createFromFile(settings.typefacePath) }.getOrDefault(Typeface.DEFAULT)
        } else Typeface.DEFAULT
    }

    private fun wrapText(text: String): PageLines {
        val out = mutableListOf<String>()
        val starts = mutableSetOf<Int>()
        val usableW = (width - settings.marginSpace * 2).coerceAtLeast(1).toFloat()
        text.split('\n').forEach { para ->
            if (para.isEmpty()) return@forEach
            starts += out.size
            val sb = StringBuilder()
            for (ch in para) {
                val candidate = sb.toString() + ch
                val w = textPaint.measureText(candidate) + settings.letterSpacing * candidate.length
                if (w > usableW && sb.isNotEmpty()) {
                    out += sb.toString()
                    sb.clear()
                    sb.append(ch)
                } else sb.append(ch)
            }
            if (sb.isNotEmpty()) out += sb.toString()
        }
        return PageLines(out, starts)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!animating) {
            drawLines(canvas, curPage, 0f, 0f)
            return
        }
        when (settings.pageAnim) {
            MODE_SIMULATION -> drawCover(canvas, wideShadow = true)
            MODE_SLIDE -> drawSlide(canvas)
            MODE_SCROLL -> drawScroll(canvas)
            else -> drawCover(canvas, wideShadow = false)
        }
    }

    private fun drawLines(canvas: Canvas, page: PageLines, dx: Float, dy: Float, alpha: Int = 255) {
        if (page.lines.isEmpty()) return
        canvas.save()
        canvas.translate(dx, dy)
        textPaint.alpha = alpha
        var y = settings.marginSpace + textPaint.textSize
        for (i in page.lines.indices) {
            if (i in page.starts && i > 0) y += paragraphGap
            if (y > height - settings.marginSpace) break
            val line = page.lines[i]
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
        }
        textPaint.alpha = 255
        canvas.restore()
    }

    /** 覆盖/仿真：当前页在下层静止，目标页从边缘滑入盖住 */
    private fun drawCover(canvas: Canvas, wideShadow: Boolean) {
        val p = animProgress
        drawLines(canvas, curPage, 0f, 0f)
        val incoming = if (animDir > 0) nextPage else prevPage
        if (animDir > 0) {
            val x = width * (1 - p)
            drawLines(canvas, incoming, x, 0f)
            drawEdgeShadow(canvas, x, leftEdge = true, wide = wideShadow)
        } else {
            val x = -width * p
            drawLines(canvas, incoming, x, 0f)
            drawEdgeShadow(canvas, x + width, leftEdge = false, wide = wideShadow)
        }
    }

    /** 滑动：当前页与目标页一起水平平移 */
    private fun drawSlide(canvas: Canvas) {
        val p = animProgress
        val incoming = if (animDir > 0) nextPage else prevPage
        if (animDir > 0) {
            drawLines(canvas, curPage, -width * p, 0f)
            drawLines(canvas, incoming, width * (1 - p), 0f)
        } else {
            drawLines(canvas, curPage, width * p, 0f)
            drawLines(canvas, incoming, -width * (1 - p), 0f)
        }
    }

    /** 滚动：当前页与目标页垂直平移 */
    private fun drawScroll(canvas: Canvas) {
        val p = animProgress
        val incoming = if (animDir > 0) nextPage else prevPage
        if (animDir > 0) {
            drawLines(canvas, curPage, 0f, -height * p)
            drawLines(canvas, incoming, 0f, height * (1 - p))
        } else {
            drawLines(canvas, curPage, 0f, height * p)
            drawLines(canvas, incoming, 0f, -height * (1 - p))
        }
    }

    private fun drawEdgeShadow(canvas: Canvas, x: Float, leftEdge: Boolean, wide: Boolean) {
        val w = if (wide) 40f else 20f
        val from = if (leftEdge) Color.TRANSPARENT else Color.argb(120, 0, 0, 0)
        val to = if (leftEdge) Color.argb(120, 0, 0, 0) else Color.TRANSPARENT
        canvas.save()
        if (leftEdge) {
            shadowPaint.shader = LinearGradient(x, 0f, x + w, 0f, from, to, Shader.TileMode.CLAMP)
            canvas.drawRect(x, 0f, x + w, height.toFloat(), shadowPaint)
        } else {
            shadowPaint.shader = LinearGradient(x - w, 0f, x, 0f, from, to, Shader.TileMode.CLAMP)
            canvas.drawRect(x - w, 0f, x, height.toFloat(), shadowPaint)
        }
        canvas.restore()
    }

    private fun canGo(dir: Int): Boolean {
        val r = reader ?: return false
        return if (dir > 0) r.getPageIndex() < r.pageCount - 1 else r.getPageIndex() > 0
    }

    private fun startTurn(dir: Int, from: Float = 0f) {
        if (!canGo(dir)) return
        cancelAnim()
        animDir = dir
        animProgress = from
        animating = true
        neighborPrepared = true

        animator = ValueAnimator.ofFloat(from, 1f).apply {
            duration = 220L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animProgress = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    finishTurn(true)
                }
            })
            start()
        }
    }

    private fun finishTurn(commit: Boolean) {
        cancelAnim()
        if (commit && animDir != 0) {
            if (animDir > 0) reader?.nextPage() else reader?.prevPage()
        }
        animating = false
        animProgress = 0f
        animDir = 0
        refresh()
    }

    private fun cancelAnim() {
        animator?.cancel()
        animator = null
    }

    private fun updateDragProgress(dx: Float, dy: Float) {
        val d = if (settings.pageAnim == MODE_SCROLL) {
            if (animDir > 0) -dy else dy
        } else {
            if (animDir > 0) -dx else dx
        }
        val span = if (settings.pageAnim == MODE_SCROLL) height else width
        animProgress = (d / span).coerceIn(0f, 1f)
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x; downY = event.y; lastY = event.y
                isSwiping = false
                draggingHoriz = false
                if (animating) { cancelAnim(); animating = false }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = event.y - lastY
                val dx = event.x - downX
                val scrollMode = settings.pageAnim == MODE_SCROLL

                if (scrollMode) {
                    if (abs(dy) > 6) {
                        isSwiping = true
                        if (animDir == 0) animDir = if (dy < 0) 1 else -1
                        if (canGo(animDir)) {
                            animating = true
                            updateDragProgress(dx, dy)
                        }
                    }
                } else {
                    if (abs(dx) > abs(dy) && abs(dx) > 8) {
                        isSwiping = true
                        draggingHoriz = true
                        if (animDir == 0) animDir = if (dx < 0) 1 else -1
                        if (canGo(animDir)) {
                            animating = true
                            updateDragProgress(dx, dy)
                        }
                    } else if (abs(dy) > 4 && !draggingHoriz) {
                        isSwiping = true
                        onBrightnessDelta?.invoke(-dy / height * 100)
                    }
                }
                lastY = event.y
                return true
            }
            MotionEvent.ACTION_UP -> {
                val wasDragging = draggingHoriz || (settings.pageAnim == MODE_SCROLL && isSwiping)
                if (wasDragging) {
                    if (canGo(animDir) && animProgress > 0.25f) startTurn(animDir, animProgress)
                    else finishTurn(false)
                } else if (!isSwiping) {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (abs(dx) < 12 && abs(dy) < 12) {
                        when {
                            event.x < width * 0.3f -> startTurn(-1)
                            event.x > width * 0.7f -> startTurn(1)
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
