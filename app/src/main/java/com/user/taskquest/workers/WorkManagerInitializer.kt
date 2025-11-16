package com.user.taskquest.workers

import android.content.Context
import androidx.work.*
import java.time.Duration
import java.time.LocalDateTime
import java.time.DayOfWeek
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

/**
 * Initializes and schedules all periodic WorkManager workers.
 * Called once when the app is first launched.
 */
object WorkManagerInitializer {

    fun initialize(context: Context) {
        scheduleWeeklyQuestsWorker(context)
        scheduleBurnoutDetectionWorker(context)
        scheduleBalanceBonusWorker(context)
        scheduleCheckOverdueTasksWorker(context)
        schedulePenaltyWorker(context)
    }

    /**
     * Schedules WeeklyQuestsWorker to run every Monday at midnight.
     */
    private fun scheduleWeeklyQuestsWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val initialDelay = calculateInitialDelayToNextMonday()

        val weeklyQuestsWork = PeriodicWorkRequestBuilder<WeeklyQuestsWorker>(
            7, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "weekly_quests_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            weeklyQuestsWork
        )
    }

    /**
     * Schedules BurnoutDetectionWorker to run daily at 11 PM.
     */
    private fun scheduleBurnoutDetectionWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val initialDelay = calculateInitialDelayToNextTime(hour = 23, minute = 0)

        val burnoutWork = PeriodicWorkRequestBuilder<BurnoutDetectionWorker>(
            1, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "burnout_detection_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            burnoutWork
        )
    }

    /**
     * Schedules BalanceBonusWorker to run weekly on Sunday at midnight.
     */
    private fun scheduleBalanceBonusWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val initialDelay = calculateInitialDelayToNextSunday()

        val balanceBonusWork = PeriodicWorkRequestBuilder<BalanceBonusWorker>(
            7, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "balance_bonus_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            balanceBonusWork
        )
    }

    /**
     * Schedules CheckOverdueTasksWorker to run daily at 9 AM.
     */
    private fun scheduleCheckOverdueTasksWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val initialDelay = calculateInitialDelayToNextTime(hour = 9, minute = 0)

        val checkOverdueWork = PeriodicWorkRequestBuilder<CheckOverdueTasksWorker>(
            1, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "check_overdue_tasks_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            checkOverdueWork
        )
    }

    /**
     * Schedules PenaltyWorker to run daily at midnight.
     */
    private fun schedulePenaltyWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val initialDelay = calculateInitialDelayToNextTime(hour = 0, minute = 0)

        val penaltyWork = PeriodicWorkRequestBuilder<PenaltyWorker>(
            1, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "penalty_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            penaltyWork
        )
    }

    /**
     * Calculates delay in milliseconds until next Monday at midnight.
     */
    private fun calculateInitialDelayToNextMonday(): Long {
        val now = LocalDateTime.now()
        var nextMonday = now.with(DayOfWeek.MONDAY)
            .withHour(0)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        if (now.isAfter(nextMonday)) {
            nextMonday = nextMonday.plusWeeks(1)
        }

        return ChronoUnit.MILLIS.between(now, nextMonday)
    }

    /**
     * Calculates delay in milliseconds until next Sunday at midnight.
     */
    private fun calculateInitialDelayToNextSunday(): Long {
        val now = LocalDateTime.now()
        var nextSunday = now.with(DayOfWeek.SUNDAY)
            .withHour(0)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        if (now.isAfter(nextSunday)) {
            nextSunday = nextSunday.plusWeeks(1)
        }

        return ChronoUnit.MILLIS.between(now, nextSunday)
    }

    /**
     * Calculates delay in milliseconds until next occurrence of specified time.
     */
    private fun calculateInitialDelayToNextTime(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var nextTime = now.withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0)

        if (now.isAfter(nextTime)) {
            nextTime = nextTime.plusDays(1)
        }

        return ChronoUnit.MILLIS.between(now, nextTime)
    }
}
