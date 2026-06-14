package com.yonatan.rapsodogolf.domain.model

data class PlayerSummary(
    val id: String,
    val name: String,
    val club: String,
    val handicap: Int,
    val country: String,
    val homeCourse: String,
    val avatarUrl: String,
    val shotCount: Int,
    val averageBallSpeedMph: Double,
    val averageCarryDistanceYards: Double,
    val averageLaunchAngleDeg: Double,
    val averageSpinRateRpm: Int
)
