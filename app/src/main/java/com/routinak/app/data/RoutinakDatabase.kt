package com.routinak.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [RoutineTask::class, Habit::class, PrayerLog::class],
    version = 2,
    exportSchema = false
)
abstract class RoutinakDatabase : RoomDatabase() {
    abstract fun routineTaskDao(): RoutineTaskDao
    abstract fun habitDao(): HabitDao
    abstract fun prayerLogDao(): PrayerLogDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS habits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, frequency TEXT NOT NULL, createdAt INTEGER NOT NULL, lastCompletedAt INTEGER)")
                db.execSQL("CREATE TABLE IF NOT EXISTS prayer_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, prayerName TEXT NOT NULL, dateKey TEXT NOT NULL, completed INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_prayer_logs_prayerName_dateKey ON prayer_logs (prayerName, dateKey)")
            }
        }

        @Volatile private var INSTANCE: RoutinakDatabase? = null

        fun get(context: Context): RoutinakDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoutinakDatabase::class.java,
                    "routinak_local.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}

class RoutineRepository(
    private val dao: RoutineTaskDao,
    private val habitsDao: HabitDao,
    private val prayerDao: PrayerLogDao
) {
    val tasks: Flow<List<RoutineTask>> = dao.observeAll()
    val openTasks: Flow<List<RoutineTask>> = dao.observeOpen()
    val habits: Flow<List<Habit>> = habitsDao.observeAll()

    fun prayerLog(dateKey: String): Flow<List<PrayerLog>> = prayerDao.observeForDate(dateKey)

    suspend fun add(title: String, details: String = "", category: String = "عام", priority: Int = 2, parentId: Long? = null, dueAt: Long? = null, repeatRule: String = "none"): Long? {
        val cleanTitle = title.trim()
        return if (cleanTitle.isNotEmpty()) {
            dao.insert(RoutineTask(title = cleanTitle, details = details.trim(), category = category, priority = priority, parentId = parentId, dueAt = dueAt, repeatRule = repeatRule))
        } else null
    }

    suspend fun toggle(task: RoutineTask) = dao.setCompleted(task.id, !task.completed)
    suspend fun delete(task: RoutineTask) = dao.delete(task)
    suspend fun update(task: RoutineTask) = dao.update(task)
    suspend fun clearAll() = dao.deleteAll()

    suspend fun addHabit(title: String, frequency: String = "daily") {
        if (title.isNotBlank()) habitsDao.insert(Habit(title = title.trim(), frequency = frequency))
    }
    suspend fun completeHabit(habit: Habit) {
        habitsDao.update(habit.copy(lastCompletedAt = System.currentTimeMillis()))
    }
    suspend fun deleteHabit(habit: Habit) = habitsDao.delete(habit)
    suspend fun savePrayer(entry: PrayerLog) = prayerDao.save(entry)
}
