package com.northfield.ridgepitch.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RoofEstimateEntity::class,
        RoofFacetEntity::class,
        ShinglePresetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class RidgePitchDatabase : RoomDatabase() {
    abstract fun ridgePitchDao(): RidgePitchDao

    companion object {
        @Volatile
        private var instance: RidgePitchDatabase? = null

        fun getInstance(context: Context): RidgePitchDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RidgePitchDatabase::class.java,
                    "ridge_pitch.db",
                ).build().also { instance = it }
            }
    }
}
