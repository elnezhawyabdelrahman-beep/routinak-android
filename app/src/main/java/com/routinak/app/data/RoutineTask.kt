package com.routinak.app.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "routine_tasks")
data class RoutineTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val details: String = "",
    val category: String = "عام",
    val priority: Int = 2,
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val repeatRule: String = "none",
    val parentId: Long? = null
)

@Dao
interface RoutineTaskDao {
    @Query("SELECT * FROM routine_tasks ORDER BY completed ASC, createdAt DESC")
    fun observeAll(): Flow<List<RoutineTask>>

    @Query("SELECT * FROM routine_tasks WHERE completed = 0 ORDER BY createdAt DESC")
    fun observeOpen(): Flow<List<RoutineTask>>

    @Insert
    suspend fun insert(task: RoutineTask): Long

    @Update
    suspend fun update(task: RoutineTask)

    @Delete
    suspend fun delete(task: RoutineTask)

    @Query("UPDATE routine_tasks SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM routine_tasks")
    suspend fun deleteAll()
}
