package com.routinak.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import androidx.work.ExistingWorkPolicy
import java.util.concurrent.TimeUnit

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "تذكير من روتينك"
        val message = inputData.getString(KEY_MESSAGE) ?: "حان وقت المهمة التي حددتها."
        createReminderChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        return try {
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(applicationContext).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        }
    }

    companion object {
        const val CHANNEL_ID = "routinak_reminders"
        const val KEY_TITLE = "reminder_title"
        const val KEY_MESSAGE = "reminder_message"
    }
}

fun createReminderChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            ReminderWorker.CHANNEL_ID,
            "تذكيرات روتينك",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "تذكيرات المهام والروتين التي يحددها المستخدم" }
        manager.createNotificationChannel(channel)
    }
}

object ReminderScheduler {
    fun schedule(context: Context, uniqueId: String, title: String, message: String, delayMinutes: Long, repeatRule: String = "none") {
        val data = Data.Builder()
            .putString(ReminderWorker.KEY_TITLE, title)
            .putString(ReminderWorker.KEY_MESSAGE, message)
            .build()
        val manager = WorkManager.getInstance(context)
        val safeDelay = delayMinutes.coerceAtLeast(1)
        if (repeatRule == "daily" || repeatRule == "weekly") {
            val intervalDays = if (repeatRule == "weekly") 7L else 1L
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(intervalDays, TimeUnit.DAYS)
                .setInitialDelay(safeDelay, TimeUnit.MINUTES)
                .setInputData(data)
                .build()
            manager.enqueueUniquePeriodicWork(
                "routinak_reminder_$uniqueId",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
            )
        } else {
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(safeDelay, TimeUnit.MINUTES)
                .setInputData(data)
                .build()
            manager.enqueueUniqueWork(
                "routinak_reminder_$uniqueId",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    fun cancel(context: Context, uniqueId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("routinak_reminder_$uniqueId")
    }
}
