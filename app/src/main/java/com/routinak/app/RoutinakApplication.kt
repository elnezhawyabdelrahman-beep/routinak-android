package com.routinak.app

import android.app.Application
import com.routinak.app.data.RoutinakDatabase
import com.routinak.app.data.RoutineRepository
import com.routinak.app.notifications.createReminderChannel

class RoutinakApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        createReminderChannel(this)
    }
    val routineRepository: RoutineRepository by lazy {
        RoutineRepository(
            RoutinakDatabase.get(this).routineTaskDao(),
            RoutinakDatabase.get(this).habitDao(),
            RoutinakDatabase.get(this).prayerLogDao()
        )
    }
}
