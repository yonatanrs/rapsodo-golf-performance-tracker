package com.yonatan.rapsodogolf.ui.model

import com.yonatan.rapsodogolf.domain.model.PlayerDetail
import com.yonatan.rapsodogolf.domain.model.PlayerSummary
import com.yonatan.rapsodogolf.domain.model.Shot
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

data class PlayerSummaryUi(
    val id: String,
    val name: String,
    val club: String,
    val country: String,
    val homeCourse: String,
    val handicap: String,
    val avatarUrl: String,
    val shotCount: String,
    val averageBallSpeed: String,
    val averageCarryDistance: String,
    val averageLaunchAngle: String,
    val averageSpinRate: String,
    val carryProgress: Float,
    val speedProgress: Float
)

data class PlayerDetailUi(
    val summary: PlayerSummaryUi,
    val bestCarryDistance: String,
    val fastestBallSpeed: String,
    val consistencyScore: String,
    val consistencyProgress: Float,
    val dominantShotShape: String,
    val shots: List<ShotUi>
)

data class ShotUi(
    val id: String,
    val clubType: String,
    val ballSpeed: String,
    val launchAngle: String,
    val carryDistance: String,
    val spinRate: String,
    val smashFactor: String,
    val shotProfile: String,
    val recordedAt: String
)

fun PlayerSummary.toUi(): PlayerSummaryUi = PlayerSummaryUi(
    id = id,
    name = name,
    club = club,
    country = country,
    homeCourse = homeCourse,
    handicap = "HCP $handicap",
    avatarUrl = avatarUrl,
    shotCount = "$shotCount shots",
    averageBallSpeed = "${averageBallSpeedMph.round1()} mph",
    averageCarryDistance = "${averageCarryDistanceYards.round0()} yd",
    averageLaunchAngle = "${averageLaunchAngleDeg.round1()}°",
    averageSpinRate = "$averageSpinRateRpm rpm",
    carryProgress = (averageCarryDistanceYards / MAX_CARRY_DISTANCE_YARDS)
        .toFloat()
        .coerceIn(0f, 1f),
    speedProgress = (averageBallSpeedMph / MAX_BALL_SPEED_MPH)
        .toFloat()
        .coerceIn(0f, 1f)
)

fun PlayerDetail.toUi(): PlayerDetailUi = PlayerDetailUi(
    summary = summary.toUi(),
    bestCarryDistance = "${bestCarryDistanceYards.round0()} yd",
    fastestBallSpeed = "${fastestBallSpeedMph.round1()} mph",
    consistencyScore = "$consistencyScore%",
    consistencyProgress = (consistencyScore / 100f).coerceIn(0f, 1f),
    dominantShotShape = dominantShotShape,
    shots = shots.map { shot -> shot.toUi() }
)

fun Shot.toUi(): ShotUi = ShotUi(
    id = id,
    clubType = clubType,
    ballSpeed = "${ballSpeedMph.round1()} mph",
    launchAngle = "${launchAngleDeg.round1()}°",
    carryDistance = "${carryDistanceYards.round0()} yd",
    spinRate = "$spinRateRpm rpm",
    smashFactor = smashFactor.round2(),
    shotProfile = shotShape,
    recordedAt = recordedAt.toDisplayDateTime()
)

private const val MAX_CARRY_DISTANCE_YARDS = 320.0
private const val MAX_BALL_SPEED_MPH = 190.0

private fun Double.round0(): String = roundToInt().toString()

private fun Double.round1(): String = String.format(
    locale = Locale.US,
    format = "%.1f",
    this
)

private fun Double.round2(): String = String.format(
    locale = Locale.US,
    format = "%.2f",
    this
)

private fun Long.toDisplayDateTime(): String {
    if (this <= 0L) return "-"

    val formatter = DateTimeFormatter
        .ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)
        .withZone(ZoneId.systemDefault())

    return formatter.format(Instant.ofEpochMilli(this))
}