package com.yonatan.rapsodogolf.domain.model

data class Shot(
    val id: String,
    val playerId: String,
    val ballSpeedMph: Double,
    val launchAngleDeg: Double,
    val carryDistanceYards: Double,
    val clubType: String,
    val spinRateRpm: Int,
    val smashFactor: Double,
    val shotShape: String,
    val recordedAt: Long
)
