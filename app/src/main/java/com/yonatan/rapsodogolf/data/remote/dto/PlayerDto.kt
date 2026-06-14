package com.yonatan.rapsodogolf.data.remote.dto

import com.squareup.moshi.Json

/**
 * DTO that matches the MockAPI /players payload used for the assignment.
 */
data class PlayerDto(
    @Json(name = "id") val id: String,
    @Json(name = "createdAt") val createdAt: String = "",
    @Json(name = "name") val name: String,
    @Json(name = "avatarUrl") val avatarUrl: String = "",
    @Json(name = "club") val club: String,
    @Json(name = "handicap") val handicap: Int = 0,
    @Json(name = "country") val country: String = "Unknown",
    @Json(name = "homeCourse") val homeCourse: String = "Practice Range",
    @Json(name = "updatedAt") val updatedAt: Long = 0L
)
