import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class SoundWaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val DEFAULT_ITEM_WIDTH = 4f // dp
        private const val DEFAULT_ITEM_SPACING = 6f // dp
        private const val MIN_HEIGHT = 12f // dp
        private const val MAX_HEIGHT = 58f // dp
        private const val ANIMATION_DURATION = 500L // ms
        private const val SMOOTHING_FACTOR = 0.3f
    }

    // 尺寸相关
    private val itemWidth: Float
    private val itemSpacing: Float
    private val minHeight: Float
    private val maxHeight: Float

    // 绘制相关
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wavePath = Path()
    private val bounds = Rect()

    // 数据相关
    private val volumeData = mutableListOf<Float>()
    private var currentVolume = 0f
    private var targetVolume = 0f

    // 动画相关
    private var waveAnimator: ValueAnimator? = null
    private var currentAnimatedValue = 0f

    // 颜色
    private var waveColor = Color.parseColor("#007AFF")

    init {
        // 初始化尺寸（dp转px）
        itemWidth = dpToPx(DEFAULT_ITEM_WIDTH)
        itemSpacing = dpToPx(DEFAULT_ITEM_SPACING)
        minHeight = dpToPx(MIN_HEIGHT)
        maxHeight = dpToPx(MAX_HEIGHT)

        // 设置画笔
        paint.color = waveColor
        paint.style = Paint.Style.FILL
        paint.strokeCap = Paint.Cap.ROUND

        // 初始化动画
        setupAnimator()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bounds.set(0, 0, w, h)
        initializeData()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawWave(canvas)
    }

    /**
     * 接收新的音量数据
     * @param volume 音量值，范围建议0-1
     */
    fun addVolumeData(volume: Float) {
        val normalizedVolume = volume.coerceIn(0f, 1f)
        targetVolume = normalizedVolume

        // 平滑处理
        currentVolume = currentVolume * (1 - SMOOTHING_FACTOR) + targetVolume * SMOOTHING_FACTOR

        // 添加到数据列表
        volumeData.add(currentVolume)

        // 限制数据数量，避免内存溢出
        val maxItems = calculateMaxItems()
        if (volumeData.size > maxItems) {
            volumeData.removeAt(0)
        }

        // 开始动画
        startAnimation()
        invalidate()
    }

    /**
     * 清除所有数据
     */
    fun clearData() {
        volumeData.clear()
        currentVolume = 0f
        targetVolume = 0f
        invalidate()
    }

    /**
     * 设置波形颜色
     */
    fun setWaveColor(color: Int) {
        waveColor = color
        paint.color = waveColor
        invalidate()
    }

    private fun setupAnimator() {
        waveAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = ANIMATION_DURATION
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            addUpdateListener { animation ->
                currentAnimatedValue = animation.animatedValue as Float
                invalidate()
            }
        }
    }

    private fun startAnimation() {
        if (waveAnimator?.isRunning != true) {
            waveAnimator?.start()
        }
    }

    private fun stopAnimation() {
        waveAnimator?.cancel()
    }

    private fun initializeData() {
        // 初始化为静音状态
        repeat(calculateMaxItems()) {
            volumeData.add(0f)
        }
    }

    private fun calculateMaxItems(): Int {
        val availableWidth = width.toFloat()
        val itemTotalWidth = itemWidth + itemSpacing
        return (availableWidth / itemTotalWidth).toInt() + 2 // 多加2个确保覆盖
    }

    private fun drawWave(canvas: Canvas) {
        if (volumeData.isEmpty()) return

        val centerY = height / 2f
        val itemTotalWidth = itemWidth + itemSpacing
        val startX = width.toFloat() + itemWidth // 从右侧开始

        wavePath.reset()

        // 绘制每个音量柱
        for (i in volumeData.indices.reversed()) {
            val volume = volumeData[i]
            val x = startX - (volumeData.size - i) * itemTotalWidth + currentAnimatedValue * itemTotalWidth

            // 如果超出左边界，停止绘制
            if (x + itemWidth < 0) break

            val waveHeight = calculateWaveHeight(volume)
            val top = centerY - waveHeight / 2
            val bottom = centerY + waveHeight / 2

            // 绘制圆角矩形作为音量柱
            val rect = RectF(x, top, x + itemWidth, bottom)
            canvas.drawRoundRect(rect, itemWidth / 2, itemWidth / 2, paint)
        }
    }

    private fun calculateWaveHeight(volume: Float): Float {
        // 使用非线性映射，使小音量更明显
        val scaledVolume = if (volume < 0.3f) {
            volume * 1.5f
        } else {
            0.45f + (volume - 0.3f) * 0.55f / 0.7f
        }

        return minHeight + (scaledVolume.coerceIn(0f, 1f) * (maxHeight - minHeight))
    }

    private fun dpToPx(dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startAnimation()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }
}