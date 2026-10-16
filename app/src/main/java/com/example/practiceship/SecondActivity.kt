package com.example.practiceship

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart

class SecondActivity : AppCompatActivity() {
    private lateinit var jsonFileManager: JsonFileManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        // Жест "свайп вправо" для возврата
        findViewById<View>(android.R.id.content).setOnTouchListener(object :
            OnSwipeTouchListener(this@SecondActivity) {
            override fun onSwipeRight() {
                finish()
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            }
        })

        // Кнопка "Назад"
        findViewById<Button>(R.id.back_button).setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        try {
            // Получаем данные из intent
            val displacement = intent.getDoubleExtra(MainActivity.KEY_DISPLACEMENT, 0.0)
            val speed = intent.getDoubleExtra(MainActivity.KEY_SPEED, 0.0)
            val speedTarget = intent.getDoubleExtra(MainActivity.KEY_SPEEDTARGET, 0.0)
            val resistance = intent.getDoubleExtra(MainActivity.KEY_RESISTANCE, 0.0)
            val ship = ShipMovementCalculator(displacement, speed, speedTarget, resistance)

            // Расчет дистанции и времени
            var (distance, time) = ship.searchDistanceAndTime()

            // Проверка на пустые или некорректные значения
            if (distance <= 0.0 || time <= 0.0) {
                Toast.makeText(this, "Введите корректные данные", Toast.LENGTH_LONG).show()
                finish()
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                return
            }
            time = time/60
            // Получаем ссылки на элементы
            val yachtImage = findViewById<View>(R.id.yacht)
            val distanceLabel = findViewById<TextView>(R.id.distanceLabel)
            val moveLine = findViewById<View>(R.id.moveLine)
            val lineChart = findViewById<LineChart>(R.id.lineChart)
            val displacementValue = findViewById<TextView>(R.id.displacementValue)
            val speedValue = findViewById<TextView>(R.id.speedValue)
            val resistanceValue = findViewById<TextView>(R.id.resistanceValue)
            val speedTargetValue = findViewById<TextView>(R.id.speedTargetValue)
            val distanceValue = findViewById<TextView>(R.id.distanceValue)
            val timeValue = findViewById<TextView>(R.id.timeValue)
            val timeLabel = findViewById<TextView>(R.id.timeLabel)
            // Вывод данных
            displacementValue.text = "%.0fт".format(ship.displacement)
            speedValue.text = "%.1f".format(ship.initialVelocity)+getString(R.string.metr_seconds)
            resistanceValue.text = "%.0f".format(ship.resistanceCoefficient)
            distanceValue.text = "%.0f".format(distance)+getString(R.string.metr)
            timeValue.text = "%.2f".format(time)+getString(R.string.minutes)
            speedTargetValue.text = "%.1f".format(ship.speedTarget)+getString(R.string.metr_seconds)
            timeLabel.text = "%.2f".format(time)+getString(R.string.minutes)

            // Построение графика
            ship.setupChart(lineChart,getString(R.string.speedLegend,),getString(R.string.distanceLegend))
            yachtImage.post {
                val animation = SchematicMoveAnimation(yachtImage, moveLine, distanceLabel, distance,timeLabel,getString(R.string.metr))
                animation.start()
            }

            jsonFileManager = JsonFileManager(this)

            findViewById<Button>(R.id.btn_save).setOnClickListener {
                jsonFileManager.saveData(ship.getShipData())
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show()
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
}

