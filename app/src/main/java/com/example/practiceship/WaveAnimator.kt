package com.example.practiceship

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.LinearInterpolator

class WaveAnimator(
    view: View,
    duration: Long = 5600L,
    private val waveWidth: Float = 30f
) : Animation(view, duration, LinearInterpolator()) {

    override var repeatCount: Int = ValueAnimator.INFINITE

    init {
        view.apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                if (effectiveWaveWidth == 0f && (this as? android.widget.ImageView)?.drawable != null) {
                    start()
                }
            }
        }
    }
    private val effectiveWaveWidth: Float by lazy {
        when {
            waveWidth > 0 -> waveWidth
            else -> {
                val drawable = (view as? android.widget.ImageView)?.drawable
                drawable?.intrinsicWidth?.toFloat() ?: 0f.also {
                    view.post { start() }
                }
            }
        }
    }
    override fun createAnimator(): ValueAnimator {
        val animator = ValueAnimator.ofFloat(-1f, 1f, -1f)
        animator.addUpdateListener { animation ->
            val progress = animation.animatedValue as Float
            // Плавное движение влево и вправо
            view.translationX = progress * effectiveWaveWidth
        }
        return animator
    }



    override fun start() {
        if (effectiveWaveWidth == 0f) {
            view.post { start() }
            return
        }
        super.start()
    }
}