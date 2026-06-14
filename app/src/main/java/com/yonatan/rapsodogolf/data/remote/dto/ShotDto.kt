package com.yonatan.rapsodogolf.data.remote.dto

import com.squareup.moshi.Json

/**
 * DTO that matches the MockAPI contract exactly.
 *
 * MockAPI resource: /shots
 * Field names intentionally mirror the submitted endpoint:
 * ballSpeed, launchAngle, carryDistance, club, spinRate, smashFactor, shotDate.
 */
data class ShotDto(
    @Json(name = "id") val id: String,
    @Json(name = "createdAt") val createdAt: String = "",
    @Json(name = "playerId") val playerId: String,
    @Json(name = "club") val club: String,
    @Json(name = "ballSpeed") val ballSpeed: Double,
    @Json(name = "launchAngle") val launchAngle: Double,
    @Json(name = "carryDistance") val carryDistance: Double,
    @Json(name = "spinRate") val spinRate: Int,
    @Json(name = "smashFactor") val smashFactor: Double = 0.0,
    @Json(name = "shotDate") val shotDate: String
)
