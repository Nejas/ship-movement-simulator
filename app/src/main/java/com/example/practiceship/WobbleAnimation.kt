package com.example.practiceship

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.LinearInterpolator

class WobbleAnimator(
    view: View,
    duration: Long = 5600L,
    private val wobbleAngle: Float = 2f,
    private val wobbleOffset: Float = 2f
) : Animation(view, duration, LinearInterpolator()) {
    override var repeatCount: Int = ValueAnimator.INFINITE

    override fun createAnimator(): ValueAnimator {
        val animator = ValueAnimator.ofFloat(1f, 0f, -1f, 0f, 1f)

        animator.addUpdateListener { animation ->
            val progress = animation.animatedValue as Float
            // Наклон корабля
            view.rotation = progress * wobbleAngle
            // Легкое вертикальное смещение
            view.translationY = Math.abs(progress) * wobbleOffset
        }

        return animator
    }

    init {
        view.apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            // Центр вращения - нижняя середина
            pivotX = width / 2f
            pivotY = height.toFloat()
        }
    }
}