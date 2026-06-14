package com.yonatan.rapsodogolf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val club: String,
    val handicap: Int,
    val country: String,
    val homeCourse: String,
    val avatarUrl: String,
    val updatedAt: Long
)
