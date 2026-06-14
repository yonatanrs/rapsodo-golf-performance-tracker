package com.yonatan.rapsodogolf.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shots",
    foreignKeys = [
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId"), Index("clubType")]
)
data class ShotEntity(
    @PrimaryKey val id: String,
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
