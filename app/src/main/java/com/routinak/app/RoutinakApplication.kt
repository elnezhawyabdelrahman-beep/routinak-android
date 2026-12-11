package com.routinak.app

import android.app.Application
import com.routinak.app.data.RoutinakDatabase
import com.routinak.app.data.RoutineRepository

class RoutinakApplication : Application() {
    val routineRepository: RoutineRepository by lazy {
        RoutineRepository(RoutinakDatabase.get(this).routineTaskDao())
    }
}
