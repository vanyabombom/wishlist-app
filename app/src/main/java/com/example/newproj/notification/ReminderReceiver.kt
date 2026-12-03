package com.example.newproj.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * AlarmManager BroadcastReceiver fallback ensuring the WishList notification
 * is displayed even if the user swiped the app away from Recents.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val holidayId = intent.getLongExtra(WishNotificationHelper.EXTRA_HOLIDAY_ID, -1L)
            .takeIf { it > 0L }
        WishNotificationHelper.showNearestHolidayReminder(context.applicationContext, holidayId)
    }
}
