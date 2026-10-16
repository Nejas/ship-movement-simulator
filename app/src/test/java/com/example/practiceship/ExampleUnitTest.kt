package com.example.practiceship

import org.junit.Test

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

class ShipMovementCalculatorTest {
    @Test
    fun `calculation returns positive time and distance`() {
        val calculator = ShipMovementCalculator(
            displacement = 1_000.0,
            initialVelocity = 20.0,
            speedTarget = 10.0,
            resistanceCoefficient = 100_000.0
        )

        val (distance, time) = calculator.searchDistanceAndTime()

        assertTrue(time > 0.0)
        assertTrue(distance > 0.0)
        assertEquals(distance, calculator.distance, 0.0)
        assertEquals(time, calculator.time, 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculator rejects a nonpositive target velocity`() {
        ShipMovementCalculator(
            displacement = 1_000.0,
            initialVelocity = 20.0,
            speedTarget = 0.0,
            resistanceCoefficient = 100_000.0
        )
    }
}
