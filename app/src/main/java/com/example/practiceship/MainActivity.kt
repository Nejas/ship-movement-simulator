package com.example.practiceship

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import android.content.SharedPreferences
import android.content.res.Configuration

class MainActivity : AppCompatActivity() {
    private lateinit var animationsManager: MainAnimationsManager
    private lateinit var sharedPrefs: SharedPreferences
    companion object {
        const val KEY_DISPLACEMENT = "displacement"
        const val KEY_SPEED = "speed"
        const val KEY_SPEEDTARGET = "speedTarget"
        const val KEY_RESISTANCE = "resistance"
        const val PREFS_NAME = "AppSettings"
        const val PREFS_LANG = "app_lang"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val lang = sharedPrefs.getString(PREFS_LANG, "ru") ?: "ru"
        setAppLocale(Locale(lang))
        setContentView(R.layout.activity_main)

        animationsManager = MainAnimationsManager(
            waveView = findViewById(R.id.waves),
            shipView = findViewById(R.id.ship_image)
        ).apply {
            setupAnimations()
            startAnimations()
        }
        findViewById<Button>(R.id.btn_switch_lang).setOnClickListener {
            toggleLanguage()
        }
        findViewById<Button>(R.id.stop_engine).setOnClickListener {
            try {
                val displacementStr = findViewById<EditText>(R.id.displacement).text.toString()
                val speedStr = findViewById<EditText>(R.id.speed).text.toString()
                val resistanceStr = findViewById<EditText>(R.id.resistance).text.toString()
                val speedTargetStr = findViewById<EditText>(R.id.speedTarget).text.toString()

                when {
                    displacementStr.isEmpty() -> {
                        findViewById<EditText>(R.id.displacement).error = getString(R.string.null_input)
                        return@setOnClickListener
                    }
                    displacementStr.toDoubleOrNull()?.let { it <= 0.0 } != false -> {
                        findViewById<EditText>(R.id.displacement).error = getString(R.string.less_than0)
                        findViewById<EditText>(R.id.displacement).setText("")
                        return@setOnClickListener
                    }
                    speedStr.isEmpty() -> {
                        findViewById<EditText>(R.id.speed).error = getString(R.string.null_input)
                        return@setOnClickListener
                    }
                    speedStr.toDoubleOrNull()?.let { it <= 0.0 } != false -> {
                        findViewById<EditText>(R.id.speed).error = getString(R.string.less_than0)
                        findViewById<EditText>(R.id.speed).setText("")

                        return@setOnClickListener
                    }
                    speedTargetStr.isEmpty() -> {
                        findViewById<EditText>(R.id.speedTarget).error = getString(R.string.null_input)
                        return@setOnClickListener
                    }
                    speedTargetStr.toDoubleOrNull()?.let { it <= 0.0 } != false -> {
                        findViewById<EditText>(R.id.speedTarget).error = getString(R.string.less_than0)
                        return@setOnClickListener
                    }
                    resistanceStr.isEmpty() -> {
                        findViewById<EditText>(R.id.resistance).error = getString(R.string.null_input)
                        return@setOnClickListener
                    }
                    resistanceStr.toDoubleOrNull()?.let { it <= 0.0 } != false -> {
                        findViewById<EditText>(R.id.resistance).error = getString(R.string.less_than0)
                        findViewById<EditText>(R.id.resistance).setText("")
                        return@setOnClickListener
                    }
                    else -> {
                        val displacement = displacementStr.toDouble()
                        val speed = speedStr.toDouble()
                        val resistance = resistanceStr.toDouble()
                        val speedTarget = speedTargetStr.toDouble()

                        // Добавленная проверка
                        if (speed <= speedTarget) {
                            findViewById<EditText>(R.id.speed).error = getString(R.string.speed_difference)
                            Toast.makeText(this@MainActivity, getString(R.string.speed_difference), Toast.LENGTH_LONG).show()
                            return@setOnClickListener
                        }

                        Intent(this@MainActivity, SecondActivity::class.java).apply {
                            putExtra(KEY_DISPLACEMENT, displacement)
                            putExtra(KEY_SPEED, speed)
                            putExtra(KEY_SPEEDTARGET, speedTarget)
                            putExtra(KEY_RESISTANCE, resistance)
                            startActivity(this)
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                        }
                    }
                }
            } catch (e: NumberFormatException) {
                Toast.makeText(this, getString(R.string.correct_value_toast), Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.catch_value) + " ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }

    }
    private fun toggleLanguage() {
        val currentLang = sharedPrefs.getString(PREFS_LANG, "ru") ?: "ru"
        val newLang = if (currentLang == "en") "ru" else "en"
        sharedPrefs.edit().putString(PREFS_LANG, newLang).apply()
        setAppLocale(Locale(newLang))
        recreate()
    }

    private fun setAppLocale(locale: Locale) {
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        createConfigurationContext(config)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
    override fun onPause() {
        super.onPause()
        animationsManager.pauseAnimations()
    }

    override fun onResume() {
        super.onResume()
        animationsManager.resumeAnimations()
    }

    override fun onDestroy() {
        super.onDestroy()
        animationsManager.stopAnimations()
    }
}
