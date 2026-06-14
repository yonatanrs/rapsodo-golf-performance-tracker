package com.yonatan.rapsodogolf.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yonatan.rapsodogolf.data.local.dao.GolfDao
import com.yonatan.rapsodogolf.data.local.entity.PlayerEntity
import com.yonatan.rapsodogolf.data.local.entity.ShotEntity

@Database(
    entities = [PlayerEntity::class, ShotEntity::class],
    version = 1,
    exportSchema = true
)
abstract class RapsodoGolfDatabase : RoomDatabase() {
    abstract fun golfDao(): GolfDao
}
