package com.routinak.app

import android.app.Application
import com.routinak.app.data.RoutinakDatabase
import com.routinak.app.data.RoutineRepository\nimport com.routinak.app.notifications.createReminderChannel

class RoutinakApplication : Application() {\n    override fun onCreate() {\n        super.onCreate()\n        createReminderChannel(this)\n    }
    val routineRepository: RoutineRepository by lazy {
        RoutineRepository(RoutinakDatabase.get(this).routineTaskDao())
    }
}
