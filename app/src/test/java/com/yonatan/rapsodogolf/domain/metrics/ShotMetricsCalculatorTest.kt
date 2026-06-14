package com.yonatan.rapsodogolf.domain.metrics

import com.yonatan.rapsodogolf.domain.model.Shot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShotMetricsCalculatorTest {

    @Test
    fun `average metrics are calculated from shot list`() {
        val shots = listOf(
            shot(id = "1", carry = 250.0, speed = 151.0, launch = 12.0, spin = 2400),
            shot(id = "2", carry = 270.0, speed = 159.0, launch = 14.0, spin = 2600)
        )

        assertEquals(155.0, ShotMetricsCalculator.averageBallSpeed(shots), 0.01)
        assertEquals(260.0, ShotMetricsCalculator.averageCarryDistance(shots), 0.01)
        assertEquals(13.0, ShotMetricsCalculator.averageLaunchAngle(shots), 0.01)
        assertEquals(2500, ShotMetricsCalculator.averageSpinRate(shots))
    }

    @Test
    fun `average spin rate is rounded to nearest integer`() {
        val shots = listOf(
            shot(id = "1", spin = 2401),
            shot(id = "2", spin = 2402),
            shot(id = "3", spin = 2404)
        )

        assertEquals(2402, ShotMetricsCalculator.averageSpinRate(shots))
    }

    @Test
    fun `best carry and fastest ball speed return maximum values`() {
        val shots = listOf(
            shot(id = "1", carry = 248.0, speed = 149.0),
            shot(id = "2", carry = 284.0, speed = 166.4),
            shot(id = "3", carry = 272.0, speed = 160.2)
        )

        assertEquals(284.0, ShotMetricsCalculator.bestCarryDistance(shots), 0.01)
        assertEquals(166.4, ShotMetricsCalculator.fastestBallSpeed(shots), 0.01)
    }

    @Test
    fun `empty shot list returns safe default values`() {
        val shots = emptyList<Shot>()

        assertEquals(0.0, ShotMetricsCalculator.averageBallSpeed(shots), 0.01)
        assertEquals(0.0, ShotMetricsCalculator.averageCarryDistance(shots), 0.01)
        assertEquals(0.0, ShotMetricsCalculator.averageLaunchAngle(shots), 0.01)
        assertEquals(0, ShotMetricsCalculator.averageSpinRate(shots))
        assertEquals(0.0, ShotMetricsCalculator.bestCarryDistance(shots), 0.01)
        assertEquals(0.0, ShotMetricsCalculator.fastestBallSpeed(shots), 0.01)
        assertEquals(0, ShotMetricsCalculator.consistencyScore(shots))
        assertEquals("N/A", ShotMetricsCalculator.dominantShotShape(shots))
    }

    @Test
    fun `single shot consistency returns baseline score`() {
        val shots = listOf(
            shot(id = "1", carry = 265.0)
        )

        assertEquals(70, ShotMetricsCalculator.consistencyScore(shots))
    }

    @Test
    fun `zero average carry returns zero consistency score`() {
        val shots = listOf(
            shot(id = "1", carry = 0.0),
            shot(id = "2", carry = 0.0),
            shot(id = "3", carry = 0.0)
        )

        assertEquals(0, ShotMetricsCalculator.consistencyScore(shots))
    }

    @Test
    fun `consistency score stays within zero and one hundred`() {
        val shots = listOf(
            shot(id = "1", carry = 100.0),
            shot(id = "2", carry = 220.0),
            shot(id = "3", carry = 310.0)
        )

        val score = ShotMetricsCalculator.consistencyScore(shots)

        assertTrue(score in 0..100)
    }

    @Test
    fun `consistent carry distances produce high consistency score`() {
        val shots = listOf(
            shot(id = "1", carry = 250.0),
            shot(id = "2", carry = 252.0),
            shot(id = "3", carry = 249.0)
        )

        val score = ShotMetricsCalculator.consistencyScore(shots)

        assertTrue(score >= 95)
    }

    @Test
    fun `wide carry distance spread produces lower consistency score`() {
        val shots = listOf(
            shot(id = "1", carry = 180.0),
            shot(id = "2", carry = 250.0),
            shot(id = "3", carry = 320.0)
        )

        val score = ShotMetricsCalculator.consistencyScore(shots)

        assertTrue(score < 85)
    }

    @Test
    fun `dominant shot shape returns the most frequent profile`() {
        val shots = listOf(
            shot(id = "1", shape = "Power drive"),
            shot(id = "2", shape = "Power drive"),
            shot(id = "3", shape = "Precision iron")
        )

        assertEquals("Power drive", ShotMetricsCalculator.dominantShotShape(shots))
    }

    @Test
    fun `dominant shot shape trims whitespace before grouping`() {
        val shots = listOf(
            shot(id = "1", shape = " Power drive "),
            shot(id = "2", shape = "Power drive"),
            shot(id = "3", shape = "Precision iron")
        )

        assertEquals("Power drive", ShotMetricsCalculator.dominantShotShape(shots))
    }

    @Test
    fun `dominant shot shape ignores blank profiles`() {
        val shots = listOf(
            shot(id = "1", shape = ""),
            shot(id = "2", shape = "   "),
            shot(id = "3", shape = "High-spin wedge")
        )

        assertEquals("High-spin wedge", ShotMetricsCalculator.dominantShotShape(shots))
    }

    @Test
    fun `dominant shot shape returns no data label when all profiles are blank`() {
        val shots = listOf(
            shot(id = "1", shape = ""),
            shot(id = "2", shape = "   ")
        )

        assertEquals("N/A", ShotMetricsCalculator.dominantShotShape(shots))
    }

    @Test
    fun `dominant shot shape resolves tied profiles deterministically`() {
        val shots = listOf(
            shot(id = "1", shape = "Draw"),
            shot(id = "2", shape = "Fade")
        )

        assertEquals("Fade", ShotMetricsCalculator.dominantShotShape(shots))
    }

    private fun shot(
        id: String,
        carry: Double = 250.0,
        speed: Double = 150.0,
        launch: Double = 13.5,
        spin: Int = 2500,
        shape: String = "Power drive"
    ): Shot = Shot(
        id = id,
        playerId = "p1",
        ballSpeedMph = speed,
        launchAngleDeg = launch,
        carryDistanceYards = carry,
        clubType = "Driver",
        spinRateRpm = spin,
        smashFactor = 1.48,
        shotShape = shape,
        recordedAt = 1L
    )
}