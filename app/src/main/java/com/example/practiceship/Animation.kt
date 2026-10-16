package com.example.practiceship
import android.animation.ValueAnimator
import android.view.View

abstract class Animation(
    protected val view: View,
    protected val duration: Long,
    protected val interpolator: android.view.animation.Interpolator? = null
) {
    protected var animator: ValueAnimator? = null
    protected var isRunning = false
    abstract protected var repeatCount:Int //количесвто повтора анимации
    abstract fun createAnimator(): ValueAnimator

    open fun start() {
        if (isRunning) return
        animator = createAnimator().apply {
            this.duration = this@Animation.duration
            this.interpolator = this@Animation.interpolator
            this.repeatCount = this@Animation.repeatCount
            this.start()
        }
        isRunning = true
    }

    open fun stop() {
        animator?.cancel()
        animator = null
        isRunning = false
    }

    open fun pause() {
        animator?.pause()
        isRunning = false
    }

    open fun resume() {
        animator?.resume()
        isRunning = true
    }

}