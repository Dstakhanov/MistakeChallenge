package com.mistakechallenge.ui.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class Particle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val color: Int,
    val radius: Float,
    var alpha: Float = 1f,
    var life: Float = 1f
)

class FireworksView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var animator: ValueAnimator? = null

    private val colors = listOf(
        Color.parseColor("#FF5722"),
        Color.parseColor("#E91E63"),
        Color.parseColor("#9C27B0"),
        Color.parseColor("#3F51B5"),
        Color.parseColor("#2196F3"),
        Color.parseColor("#00BCD4"),
        Color.parseColor("#4CAF50"),
        Color.parseColor("#FFEB3B"),
        Color.parseColor("#FF9800"),
        Color.parseColor("#F44336"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#00FF88")
    )

    fun startFireworks() {
        particles.clear()
        animator?.cancel()

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 3500
            repeatCount = 1
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                val progress = anim.animatedFraction
                if (progress < 0.4f && width > 0 && height > 0) {
                    // Spawn new bursts periodically
                    if (Random.nextFloat() < 0.3f) {
                        spawnBurst()
                    }
                }
                updateParticles()
                invalidate()
            }
            start()
        }
    }

    private fun spawnBurst() {
        val cx = Random.nextFloat() * width
        val cy = Random.nextFloat() * (height * 0.6f) + height * 0.1f
        val color = colors[Random.nextInt(colors.size)]
        val particleCount = Random.nextInt(30, 60)

        repeat(particleCount) {
            val angle = (Random.nextFloat() * 360).toDouble()
            val speed = Random.nextFloat() * 18f + 4f
            val vx = (cos(Math.toRadians(angle)) * speed).toFloat()
            val vy = (sin(Math.toRadians(angle)) * speed).toFloat()
            val particleColor = if (Random.nextBoolean()) color else colors[Random.nextInt(colors.size)]
            particles.add(
                Particle(
                    x = cx,
                    y = cy,
                    vx = vx,
                    vy = vy,
                    color = particleColor,
                    radius = Random.nextFloat() * 6f + 3f
                )
            )
        }
    }

    private fun updateParticles() {
        val gravity = 0.4f
        val friction = 0.97f
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx * friction
            p.y += p.vy + gravity
            p.life -= 0.018f
            p.alpha = p.life.coerceIn(0f, 1f)
            if (p.life <= 0f) {
                iterator.remove()
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        particles.forEach { p ->
            paint.color = p.color
            paint.alpha = (p.alpha * 255).toInt()
            canvas.drawCircle(p.x, p.y, p.radius * p.alpha, paint)
        }
    }

    fun stopFireworks() {
        animator?.cancel()
        particles.clear()
        invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopFireworks()
    }
}
