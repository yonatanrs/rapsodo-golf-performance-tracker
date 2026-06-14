package com.yonatan.rapsodogolf.data.mapper

import com.yonatan.rapsodogolf.data.local.entity.PlayerEntity
import com.yonatan.rapsodogolf.data.local.entity.PlayerWithShotsEntity
import com.yonatan.rapsodogolf.data.local.entity.ShotEntity
import com.yonatan.rapsodogolf.data.remote.dto.PlayerDto
import com.yonatan.rapsodogolf.data.remote.dto.ShotDto
import com.yonatan.rapsodogolf.domain.metrics.ShotMetricsCalculator
import com.yonatan.rapsodogolf.domain.model.PlayerDetail
import com.yonatan.rapsodogolf.domain.model.PlayerSummary
import com.yonatan.rapsodogolf.domain.model.Shot
import java.time.Instant
import java.util.Locale

fun PlayerDto.toEntity(): PlayerEntity = PlayerEntity(
    id = id,
    name = name.trim(),
    club = club.normalizeClubName(),
    handicap = handicap,
    country = country.trim(),
    homeCourse = homeCourse.trim(),
    avatarUrl = avatarUrl.trim(),
    updatedAt = updatedAt
)

fun ShotDto.toEntity(): ShotEntity {
    val normalizedClub = club.normalizeClubName()

    return ShotEntity(
        id = id,
        playerId = playerId,
        ballSpeedMph = ballSpeed,
        launchAngleDeg = launchAngle,
        carryDistanceYards = carryDistance,
        clubType = normalizedClub,
        spinRateRpm = spinRate,
        smashFactor = smashFactor,
        shotShape = inferShotProfile(normalizedClub),
        recordedAt = shotDate.toEpochMillisOrZero()
    )
}

fun ShotEntity.toDomain(): Shot = Shot(
    id = id,
    playerId = playerId,
    ballSpeedMph = ballSpeedMph,
    launchAngleDeg = launchAngleDeg,
    carryDistanceYards = carryDistanceYards,
    clubType = clubType,
    spinRateRpm = spinRateRpm,
    smashFactor = smashFactor,
    shotShape = shotShape,
    recordedAt = recordedAt
)

fun PlayerWithShotsEntity.toSummary(): PlayerSummary {
    val domainShots = shots.map { shotEntity -> shotEntity.toDomain() }

    return PlayerSummary(
        id = player.id,
        name = player.name,
        club = player.club,
        handicap = player.handicap,
        country = player.country,
        homeCourse = player.homeCourse,
        avatarUrl = player.avatarUrl,
        shotCount = domainShots.size,
        averageBallSpeedMph = ShotMetricsCalculator.averageBallSpeed(domainShots),
        averageCarryDistanceYards = ShotMetricsCalculator.averageCarryDistance(domainShots),
        averageLaunchAngleDeg = ShotMetricsCalculator.averageLaunchAngle(domainShots),
        averageSpinRateRpm = ShotMetricsCalculator.averageSpinRate(domainShots)
    )
}

fun PlayerWithShotsEntity.toDetail(): PlayerDetail {
    val domainShots = shots
        .map { shotEntity -> shotEntity.toDomain() }
        .sortedByDescending { shot -> shot.recordedAt }

    return PlayerDetail(
        summary = toSummary(),
        shots = domainShots,
        bestCarryDistanceYards = ShotMetricsCalculator.bestCarryDistance(domainShots),
        fastestBallSpeedMph = ShotMetricsCalculator.fastestBallSpeed(domainShots),
        consistencyScore = ShotMetricsCalculator.consistencyScore(domainShots),
        dominantShotShape = ShotMetricsCalculator.dominantShotShape(domainShots)
    )
}

private fun String.normalizeClubName(): String = trim()
    .split(Regex("\\s+"))
    .filter { token -> token.isNotBlank() }
    .joinToString(" ") { token ->
        token.lowercase(Locale.US).replaceFirstChar { char ->
            char.titlecase(Locale.US)
        }
    }
    .replace("Pga", "PGA")

private fun String.toEpochMillisOrZero(): Long = runCatching {
    Instant.parse(this).toEpochMilli()
}.getOrDefault(0L)

/**
 * The submitted MockAPI shot payload does not include a shot-shape field.
 * The app keeps the API contract simple and derives an explainable performance
 * profile from club, speed, carry, launch, and spin metrics.
 */
private fun ShotDto.inferShotProfile(normalizedClub: String): String = when {
    normalizedClub == "Driver" && ballSpeed >= 160.0 -> "Power drive"
    normalizedClub.contains("Wood", ignoreCase = true) && carryDistance >= 240.0 -> "Long carry"
    normalizedClub.contains("Hybrid", ignoreCase = true) -> "Controlled hybrid"
    normalizedClub.contains("Wedge", ignoreCase = true) && spinRate >= 9000 -> "High-spin wedge"
    normalizedClub.contains("Iron", ignoreCase = true) && launchAngle >= 18.0 -> "Precision iron"
    else -> "Balanced strike"
}