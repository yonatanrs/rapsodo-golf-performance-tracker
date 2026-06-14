package com.yonatan.rapsodogolf.domain.metrics

import com.yonatan.rapsodogolf.domain.model.Shot
import kotlin.math.abs
import kotlin.math.roundToInt

object ShotMetricsCalculator {

    fun averageBallSpeed(shots: List<Shot>): Double =
        shots.averageOfOrZero { it.ballSpeedMph }

    fun averageCarryDistance(shots: List<Shot>): Double =
        shots.averageOfOrZero { it.carryDistanceYards }

    fun averageLaunchAngle(shots: List<Shot>): Double =
        shots.averageOfOrZero { it.launchAngleDeg }

    fun averageSpinRate(shots: List<Shot>): Int =
        shots.averageOfOrZero { it.spinRateRpm.toDouble() }.roundToInt()

    fun bestCarryDistance(shots: List<Shot>): Double =
        shots.maxOfOrNull { it.carryDistanceYards } ?: 0.0

    fun fastestBallSpeed(shots: List<Shot>): Double =
        shots.maxOfOrNull { it.ballSpeedMph } ?: 0.0

    fun dominantShotShape(shots: List<Shot>): String {
        if (shots.isEmpty()) return NO_DATA_LABEL

        return shots
            .asSequence()
            .map { shot -> shot.shotShape.trim() }
            .filter { shotShape -> shotShape.isNotBlank() }
            .groupingBy { shotShape -> shotShape }
            .eachCount()
            .maxWithOrNull(
                compareBy<Map.Entry<String, Int>> { entry -> entry.value }
                    .thenBy { entry -> entry.key }
            )
            ?.key
            ?: NO_DATA_LABEL
    }

    /**
     * Returns an explainable consistency score based on carry-distance stability.
     *
     * A higher score means the player's carry distances are tighter around the
     * average carry distance. The score is bounded between 0 and 100 so it is safe
     * to render directly in the UI.
     */
    fun consistencyScore(shots: List<Shot>): Int {
        if (shots.isEmpty()) return 0
        if (shots.size == 1) return SINGLE_SHOT_BASELINE_SCORE

        val averageCarry = averageCarryDistance(shots)
        if (averageCarry == 0.0) return 0

        val meanAbsoluteDeviation = shots
            .sumOf { shot -> abs(shot.carryDistanceYards - averageCarry) } / shots.size

        return (MAX_SCORE - (meanAbsoluteDeviation / averageCarry * MAX_SCORE))
            .roundToInt()
            .coerceIn(MIN_SCORE, MAX_SCORE)
    }

    private const val NO_DATA_LABEL = "N/A"
    private const val SINGLE_SHOT_BASELINE_SCORE = 70
    private const val MIN_SCORE = 0
    private const val MAX_SCORE = 100
}

private inline fun List<Shot>.averageOfOrZero(selector: (Shot) -> Double): Double {
    if (isEmpty()) return 0.0

    return sumOf(selector) / size
}