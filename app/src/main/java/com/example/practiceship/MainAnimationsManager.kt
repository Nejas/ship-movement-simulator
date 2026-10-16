package com.example.practiceship
import android.view.View


/**
 * Менеджер для управления всеми анимациями корабля
 * @param waveView View для анимации волн
 * @param windView View для анимации ветра
 */
class MainAnimationsManager(
    private val waveView: View,
    private val shipView:View,
// Создаем аниматор

) {
    private lateinit var waveAnimator: WaveAnimator
    private lateinit var shipAnimator: WobbleAnimator

    /**
     * Инициализирует аниматоры (должен вызываться перед использованием)
     */
    fun setupAnimations() {
        waveAnimator = WaveAnimator(waveView)
        shipAnimator = WobbleAnimator(shipView)
    }

    /**
     * Запускает все анимации
     */
    fun startAnimations() {
        waveAnimator.start()
        shipAnimator.start()
    }

    /**
     * Останавливает все анимации
     */
    fun stopAnimations() {
        waveAnimator.stop()
        shipAnimator.stop()
    }

    /**
     * Ставит анимации на паузу
     */
    fun pauseAnimations() {
        waveAnimator.pause()
        shipAnimator.pause()
    }

    /**
     * Возобновляет анимации после паузы
     */
    fun resumeAnimations() {
        waveAnimator.resume()
        shipAnimator.resume()
    }
}