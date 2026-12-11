package com.routinak.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [RoutineTask::class], version = 1, exportSchema = false)
abstract class RoutinakDatabase : RoomDatabase() {
    abstract fun routineTaskDao(): RoutineTaskDao

    companion object {
        @Volatile private var INSTANCE: RoutinakDatabase? = null

        fun get(context: Context): RoutinakDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoutinakDatabase::class.java,
                    "routinak_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}

class RoutineRepository(private val dao: RoutineTaskDao) {
    val tasks: Flow<List<RoutineTask>> = dao.observeAll()
    val openTasks: Flow<List<RoutineTask>> = dao.observeOpen()

    suspend fun add(title: String, details: String = "", category: String = "عام", priority: Int = 2, parentId: Long? = null) {
        val cleanTitle = title.trim()
        if (cleanTitle.isNotEmpty()) {
            dao.insert(RoutineTask(title = cleanTitle, details = details.trim(), category = category, priority = priority, parentId = parentId))
        }
    }

    suspend fun toggle(task: RoutineTask) = dao.setCompleted(task.id, !task.completed)
    suspend fun delete(task: RoutineTask) = dao.delete(task)
    suspend fun update(task: RoutineTask) = dao.update(task)
    suspend fun clearAll() = dao.deleteAll()
}
