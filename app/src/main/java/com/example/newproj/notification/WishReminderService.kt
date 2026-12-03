package com.example.newproj.notification

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Android Service responsible for reading the nearest holiday and wishes from SQLite
 * and posting notifications even when the Activity is closed.
 */
class WishReminderService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var scheduledJob: Job? = null
    private var pendingTriggerTimeMillis: Long = 0L
    private var pendingHolidayId: Long? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_SHOW_NOW
        val holidayId = intent?.getLongExtra(WishNotificationHelper.EXTRA_HOLIDAY_ID, -1L)
            ?.takeIf { it > 0L }

        when (action) {
            ACTION_SHOW_NOW -> {
                startInForeground(delaySeconds = 0)
                scheduledJob?.cancel()
                scheduledJob = serviceScope.launch {
                    WishNotificationHelper.showNearestHolidayReminder(applicationContext, holidayId)
                    WishNotificationHelper.cancelAlarmFallback(applicationContext)
                    pendingTriggerTimeMillis = 0L
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }

            ACTION_SCHEDULE_DELAY -> {
                val delaySeconds = intent?.getIntExtra(EXTRA_DELAY_SECONDS, 5)?.coerceAtLeast(1) ?: 5
                val delayMillis = delaySeconds * 1000L
                pendingHolidayId = holidayId
                pendingTriggerTimeMillis = System.currentTimeMillis() + delayMillis

                startInForeground(delaySeconds = delaySeconds)
                // Schedule AlarmManager backup in case the OS or user terminates the task
                WishNotificationHelper.scheduleAlarmFallback(applicationContext, delayMillis, holidayId)

                scheduledJob?.cancel()
                scheduledJob = serviceScope.launch {
                    delay(delayMillis)
                    WishNotificationHelper.cancelAlarmFallback(applicationContext)
                    WishNotificationHelper.showNearestHolidayReminder(applicationContext, holidayId)
                    pendingTriggerTimeMillis = 0L
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }

            ACTION_CANCEL -> {
                scheduledJob?.cancel()
                WishNotificationHelper.cancelAlarmFallback(applicationContext)
                pendingTriggerTimeMillis = 0L
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_REDELIVER_INTENT
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        val remainingMillis = pendingTriggerTimeMillis - System.currentTimeMillis()
        if (remainingMillis > 0L) {
            WishNotificationHelper.scheduleAlarmFallback(
                applicationContext,
                remainingMillis,
                pendingHolidayId
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun startInForeground(delaySeconds: Int) {
        val notification = WishNotificationHelper.buildServiceStatusNotification(
            context = applicationContext,
            delaySeconds = delaySeconds
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                WishNotificationHelper.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(WishNotificationHelper.SERVICE_NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val ACTION_SHOW_NOW = "com.example.newproj.action.SHOW_NOW"
        const val ACTION_SCHEDULE_DELAY = "com.example.newproj.action.SCHEDULE_DELAY"
        const val ACTION_CANCEL = "com.example.newproj.action.CANCEL_REMINDER"
        const val EXTRA_DELAY_SECONDS = "extra_delay_seconds"

        fun triggerNow(context: Context, holidayId: Long? = null) {
            val intent = Intent(context, WishReminderService::class.java).apply {
                action = ACTION_SHOW_NOW
                holidayId?.let { putExtra(WishNotificationHelper.EXTRA_HOLIDAY_ID, it) }
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun scheduleAfterDelay(context: Context, delaySeconds: Int, holidayId: Long? = null) {
            val intent = Intent(context, WishReminderService::class.java).apply {
                action = ACTION_SCHEDULE_DELAY
                putExtra(EXTRA_DELAY_SECONDS, delaySeconds)
                holidayId?.let { putExtra(WishNotificationHelper.EXTRA_HOLIDAY_ID, it) }
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
