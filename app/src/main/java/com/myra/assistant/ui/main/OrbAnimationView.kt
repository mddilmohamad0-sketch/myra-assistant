package com.myra.assistant.ui.main

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import kotlin.math.cos
import kotlin.math.sin

class OrbAnimationView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var rotationAngle = 0f
    private var pulseScale = 1f
    private var glowAlpha = 120
    private var currentState = OrbState.IDLE

    enum class OrbState { IDLE, LISTENING, SPEAKING, THINKING }

    private val rotationAnimator = ValueAnimator.ofFloat(0f, 360f).apply {
        duration = 3000
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener { rotationAngle = it.animatedValue as Float }
    }

    private val pulseAnimator = ValueAnimator.ofFloat(1f, 1.15f, 1f).apply {
        duration = 1500
        repeatCount = ValueAnimator.INFINITE
        interpolator = FastOutSlowInInterpolator()
        addUpdateListener { pulseScale = it.animatedValue as Float }
    }

    private val glowAnimator = ValueAnimator.ofInt(120, 220).apply {
        duration = 1500
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener { glowAlpha = it.animatedValue as Int }
    }

    init {
        pulseAnimator.start()
        glowAnimator.start()
    }

    fun setState(state: OrbState) {
        currentState = state
        when (state) {
            OrbState.IDLE -> rotationAnimator.cancel()
            OrbState.LISTENING, OrbState.SPEAKING -> if (!rotationAnimator.isRunning) rotationAnimator.start()
            OrbState.THINKING -> {}
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val centerY = height / 2f
        val baseRadius = width / 4f

        val glowGradient = RadialGradient(centerX, centerY, baseRadius * 1.6f,
            intArrayOf(Color.argb(glowAlpha, 255, 23, 68), Color.argb(0, 255, 23, 68)), null, Shader.TileMode.CLAMP)
        paint.shader = glowGradient
        canvas.drawCircle(centerX, centerY, baseRadius * 1.6f, paint)

        val orbColor = when (currentState) {
            OrbState.IDLE -> Color.rgb(183, 28, 28)
            OrbState.LISTENING -> Color.rgb(255, 23, 68)
            OrbState.SPEAKING -> Color.rgb(224, 64, 251)
            OrbState.THINKING -> Color.rgb(64, 196, 255)
        }

        val orbGradient = RadialGradient(centerX - baseRadius * 0.3f, centerY - baseRadius * 0.3f, baseRadius,
            intArrayOf(Color.argb(255, 255, 255, 255), orbColor), null, Shader.TileMode.CLAMP)
        paint.shader = orbGradient
        canvas.drawCircle(centerX, centerY, baseRadius * pulseScale, paint)

        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = orbColor
        for (i in 1..3) {
            val ringRadius = baseRadius * (1.2f + i * 0.15f) * pulseScale
            paint.alpha = (255 - i * 40).coerceAtLeast(100)
            canvas.save()
            canvas.rotate(rotationAngle, centerX, centerY)
            canvas.drawCircle(centerX, centerY, ringRadius, paint)
            canvas.restore()
        }
    }
}