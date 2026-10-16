package com.example.practiceship

import android.graphics.Color
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.io.Serializable
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.abs

class ShipMovementCalculator(
    var displacement: Double,
    var initialVelocity: Double,
    var speedTarget: Double,
    var resistanceCoefficient: Double
) {
    init {
        require(displacement > 0) { "Displacement must be positive." }
        require(initialVelocity > speedTarget) { "Initial velocity must exceed target velocity." }
        require(speedTarget > 0) { "Target velocity must be positive." }
        require(resistanceCoefficient > 0) { "Resistance coefficient must be positive." }
    }

    val mass: Double
        get() = displacement * 1000 / 9.81
    var time:Double = 0.0
    var distance:Double = 0.0
    companion object {
        private const val E = 0.01 // Точность
        private const val TIME_STEP = 0.01 //
        private const val NUM_POINTS = 100 // Количество точек для графиков
    }
    data class ShipData(
        val displacement: Double,
        val initialVelocity: Double,
        val speedTarget: Double,
        val resistanceCoefficient: Double,
        val time: Double,
        val distance: Double
    ) : Serializable
    // Метод Рунге-Кутта 4-го порядка
    private fun rungeKutta4(t: Double, v: Double, dt: Double): Double {
        val k1 = dt * calculateAcceleration(v)
        val k2 = dt * calculateAcceleration(v + k1 / 2)
        val k3 = dt * calculateAcceleration(v + k2 / 2)
        val k4 = dt * calculateAcceleration(v + k3)
        return v + (k1 + 2 * k2 + 2 * k3 + k4) / 6
    }

    // Расчет ускорения
    private fun calculateAcceleration(v: Double): Double {
        return -resistanceCoefficient * v.pow(2) / mass
    }

    // Получение скорости по времени
    private fun getVelocityOverTime(maxTime: Double = 30.0): List<Pair<Double, Double>> {
        val result = mutableListOf<Pair<Double, Double>>()
        var t = 0.0
        var v = initialVelocity
        result.add(t to v)

        while (t <= maxTime) {
            v = rungeKutta4(t, v, TIME_STEP)
            t += TIME_STEP
            result.add(t to v)
        }

        return result
    }

    // Аппроксимация методом наименьших квадратов
    private fun leastSquaresApproximation(data: List<Pair<Double, Double>>): (Double) -> Double {
        val x = data.map { it.first }
        val y = data.map { it.second }

        val matrix = Array(4) { DoubleArray(5) }

        for (i in 0..3) {
            for (j in 0..3) {
                matrix[i][j] = x.sumOf { xVal -> xVal.pow((i + j).toDouble()) }
            }
            matrix[i][4] = y.withIndex().sumOf { (idx, yVal) -> yVal * x[idx].pow(i.toDouble()) }
        }

        gaussElimination(matrix)

        val coefficients = DoubleArray(4)
        for (i in 3 downTo 0) {
            coefficients[i] = matrix[i][4]
            for (j in i + 1..3) {
                coefficients[i] -= matrix[i][j] * coefficients[j]
            }
            coefficients[i] /= matrix[i][i]
        }

        return { t ->
            coefficients[0] +
                    coefficients[1] * t +
                    coefficients[2] * t.pow(2) +
                    coefficients[3] * t.pow(3)
        }
    }

    // Метод Гаусса для решения СЛАУ
    private fun gaussElimination(matrix: Array<DoubleArray>) {
        val n = matrix.size

        for (i in 0 until n) {
            var maxRow = i
            for (k in i + 1 until n) {
                if (abs(matrix[k][i]) > abs(matrix[maxRow][i])) {
                    maxRow = k
                }
            }
            val temp = matrix[i]
            matrix[i] = matrix[maxRow]
            matrix[maxRow] = temp

            for (k in i + 1 until n) {
                val factor = matrix[k][i] / matrix[i][i]
                for (j in i..4) {
                    matrix[k][j] -= factor * matrix[i][j]
                }
            }
        }
    }

    // Нахождение времени достижения целевой скорости
    private fun findTimeToTargetVelocity(vFunc: (Double) -> Double, maxTime: Double = 30.0): Double {
        var a = 0.0
        var b = maxTime
        var c: Double

        while (abs(b - a) > E) {
            c = a - (vFunc(a) - speedTarget) * (b - a) /
                    ((vFunc(b) - speedTarget) - (vFunc(a) - speedTarget))

            if (abs(vFunc(c) - speedTarget) < E) {
                return c
            }

            if ((vFunc(a) - speedTarget) * (vFunc(c) - speedTarget) < 0) {
                b = c
            }
            else {
                a = c
            }
        }

        return (a + b) / 2
    }

    // Численное интегрирование методом Симпсона
    private fun simpsonIntegration(func: (Double) -> Double, a: Double, b: Double, n: Int = 100): Double {
        val h = (b - a) / n
        var sum = func(a) + func(b)

        for (i in 1 until n) {
            val x = a + i * h
            sum += if (i % 2 == 0) 2 * func(x) else 4 * func(x)
        }

        return sum * h / 3
    }

    // Аналитическое решение для расстояния
    private fun calculateDistance(time: Double): Double {
        return (mass / resistanceCoefficient) *
                ln(1.0 + (resistanceCoefficient * initialVelocity * time) / mass)
    }

    // Время до достижения целевой скорости
    private fun calculateStoppingTime(): Double {
        return (mass / resistanceCoefficient) *
                ((1.0 / speedTarget) - (1.0 / initialVelocity))
    }


    // Генерация данных для графика расстояния
    private fun generateDistanceData(): List<Entry> {
        val entries = mutableListOf<Entry>()
        val maxTime = calculateStoppingTime()
        val step = maxTime / NUM_POINTS

        var time = 0.0
        repeat(NUM_POINTS + 1) {
            val distance = calculateDistance(time)
            entries.add(Entry(time.toFloat(), distance.toFloat()))
            time += step
        }

        return entries
    }

    // Основной расчет движения
    fun searchDistanceAndTime(): Pair<Double, Double> {
        val velocityData = getVelocityOverTime()
        val vFunc = leastSquaresApproximation(velocityData)
        time = findTimeToTargetVelocity(vFunc,30.0)
        distance = simpsonIntegration(vFunc, 0.0, time)

        return distance to time
    }

    // Аналитическое решение для скорости
    private fun calculateVelocity(time: Double): Double {
        return initialVelocity / (1.0 + (resistanceCoefficient * initialVelocity * time) / mass)
    }
    private fun generateSpeedData(): List<Entry> {
        val entries = mutableListOf<Entry>()
        val maxTime = calculateStoppingTime()
        val step = maxTime / NUM_POINTS

        var time = 0.0
        repeat(NUM_POINTS + 1) {
            val velocity = calculateVelocity(time)
            entries.add(Entry(time.toFloat(), velocity.toFloat()))
            time += step
        }

        return entries
    }
    fun setupChart(chart: LineChart, speedLegend:String, distanceLegend:String) {
        // Генерация данных
        val (distance, time) = searchDistanceAndTime()
        val speedEntries = generateSpeedData()
        val distanceEntries = generateDistanceData()

        // Создание наборов данных
        val speedDataSet = LineDataSet(speedEntries, speedLegend).apply {
            color = Color.RED
            lineWidth = 2.5f
            setDrawCircles(false)
            valueTextSize = 10f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            axisDependency = com.github.mikephil.charting.components.YAxis.AxisDependency.LEFT
        }

        val distanceDataSet = LineDataSet(distanceEntries, distanceLegend).apply {
            color = Color.BLUE
            lineWidth = 2.5f
            setDrawCircles(false)
            valueTextSize = 10f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            axisDependency = com.github.mikephil.charting.components.YAxis.AxisDependency.RIGHT
        }

        // Настройка графика
        chart.apply {
            data = LineData(speedDataSet, distanceDataSet)
            description.isEnabled = false
            setTouchEnabled(true)
            setPinchZoom(true)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                textColor = Color.BLACK
                axisLineColor = Color.GRAY
                textSize = 14f
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
                axisMaximum = time.toFloat()
                valueFormatter = object : ValueFormatter() {
                    override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                        val minutes = value / 60f
                        return "%.1f".format(minutes)  // Без "мин"
                    }
                }
            }

            // Левая ось Y (скорость)
            axisLeft.apply {
                textColor = Color.RED
                axisLineColor = Color.RED
                setLabelCount(6, true)
                textSize = 10f
                axisMinimum = 0f
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "%.1f".format(value)
                    }
                }
            }

            // Правая ось Y (расстояние)
            axisRight.apply {
                textColor = Color.BLUE
                axisLineColor = Color.BLUE
                setLabelCount(6, true)
                textSize = 10f
                axisMinimum = 0f
                setDrawGridLines(false)
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "%.1f".format(value)
                    }
                }
            }

            // Легенда
            legend.apply {
                textSize = 12f
                textColor = Color.BLACK
                form = com.github.mikephil.charting.components.Legend.LegendForm.LINE
            }

            // Отключение лишних элементов
            setDrawBorders(false)
            setDrawGridBackground(false)

            animateXY(1500, 1500)
            invalidate()
        }
    }
    fun getShipData(): ShipData {
        return ShipData(
            displacement,
            initialVelocity,
            speedTarget,
            resistanceCoefficient,
            time/60,
            distance
        )
    }
}

