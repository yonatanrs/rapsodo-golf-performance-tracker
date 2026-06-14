package com.yonatan.rapsodogolf.domain.model

data class PlayerDetail(
    val summary: PlayerSummary,
    val shots: List<Shot>,
    val bestCarryDistanceYards: Double,
    val fastestBallSpeedMph: Double,
    val consistencyScore: Int,
    val dominantShotShape: String
)
