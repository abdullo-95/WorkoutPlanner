package com.example.workoutplanner.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class WorkoutReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        NotificationHelper.showNotification(
            context = applicationContext,
            title = "Время для тренировки!",
            message = "Не забудьте выполнить запланированную тренировку в Workout Planner."
        )
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_workout_reminder"

        fun schedule(context: Context, intervalHours: Long = 24L) {
            val request = PeriodicWorkRequestBuilder<WorkoutReminderWorker>(
                intervalHours,
                TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
