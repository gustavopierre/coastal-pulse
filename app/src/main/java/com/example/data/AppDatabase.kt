package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SurfSpotDao {
    @Query("SELECT * FROM surf_spots ORDER BY timestamp DESC")
    fun getAllSpotsFlow(): Flow<List<SurfSpot>>

    @Query("SELECT * FROM surf_spots WHERE isRecent = 1 ORDER BY timestamp DESC")
    fun getRecentSpotsFlow(): Flow<List<SurfSpot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpots(spots: List<SurfSpot>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpot(spot: SurfSpot)

    @Update
    suspend fun updateSpot(spot: SurfSpot)

    @Query("UPDATE surf_spots SET timestamp = :time, isRecent = 1 WHERE id = :spotId")
    suspend fun markSpotAsRecent(spotId: String, time: Long = System.currentTimeMillis())

    @Query("DELETE FROM surf_spots")
    suspend fun clearAll()
}

@Database(entities = [SurfSpot::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun surfSpotDao(): SurfSpotDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "coastal_pulse_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
