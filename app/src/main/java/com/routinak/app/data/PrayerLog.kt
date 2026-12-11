package com.routinak.app.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "prayer_logs",
    indices = [Index(value = ["prayerName", "dateKey"], unique = true)]
)
data class PrayerLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prayerName: String,
    val dateKey: String,
    val completed: Boolean = false
)

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey ORDER BY id")
    fun observeForDate(dateKey: String): Flow<List<PrayerLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: PrayerLog)

    @Query("SELECT COUNT(*) FROM prayer_logs WHERE dateKey = :dateKey AND completed = 1")
    suspend fun completedCount(dateKey: String): Int
}
