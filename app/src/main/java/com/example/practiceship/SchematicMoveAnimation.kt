package com.example.practiceship

import android.animation.Animator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.LinearInterpolator
import android.widget.TextView

class SchematicMoveAnimation(
    private val shipView: View,
    private val moveLine: View,
    private val distanceLabel: TextView,
    private val finalDistanceMeters: Double,
    private val timeLabel: TextView,
    private val unitsOfMesurement: String,
    duration: Long = 4000L
) : Animation(shipView, duration, LinearInterpolator()) {

    override var repeatCount: Int = 0

    override fun createAnimator(): ValueAnimator {
        val parentWidth = (shipView.parent as View).width
        val viewWidth = shipView.width
        val maxTranslation = (parentWidth - viewWidth - 200).toFloat()

        // Скрыть timeLabel до завершения
        timeLabel.visibility = View.INVISIBLE

        val animator = ValueAnimator.ofFloat(0f, maxTranslation)

        animator.addUpdateListener { animation ->
            val translationX = animation.animatedValue as Float

            shipView.translationX = translationX
            val params = moveLine.layoutParams
            params.width = translationX.toInt() + viewWidth / 2
            moveLine.layoutParams = params

            val currentMeters = (translationX / maxTranslation) * finalDistanceMeters
            distanceLabel.text = "%.0f".format(currentMeters) + unitsOfMesurement
        }

        animator.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator, isReverse: Boolean) {
                // Плавное появление
                timeLabel.visibility = View.VISIBLE
                val fadeIn = AlphaAnimation(0f, 1f)
                fadeIn.duration = 800
                fadeIn.fillAfter = true
                timeLabel.startAnimation(fadeIn)
            }
        })

        return animator
    }
}