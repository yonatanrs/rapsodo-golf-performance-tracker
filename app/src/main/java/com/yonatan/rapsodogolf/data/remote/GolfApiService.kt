package com.yonatan.rapsodogolf.data.remote

import com.yonatan.rapsodogolf.data.remote.dto.PlayerDto
import com.yonatan.rapsodogolf.data.remote.dto.ShotDto
import retrofit2.http.GET

interface GolfApiService {
    @GET("players")
    suspend fun getPlayers(): List<PlayerDto>

    @GET("shots")
    suspend fun getShots(): List<ShotDto>
}
