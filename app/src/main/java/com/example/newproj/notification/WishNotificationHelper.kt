package com.example.newproj.notification

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.newproj.MainActivity
import com.example.newproj.R
import com.example.newproj.data.db.WishListDbHelper
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.repository.WishListRepository
import com.example.newproj.ui.util.FormatUtils

object WishNotificationHelper {

    const val CHANNEL_REMINDERS = "wishlist_reminders"
    const val CHANNEL_SERVICE = "wishlist_service_channel"

    const val REMINDER_NOTIFICATION_ID = 1001
    const val SERVICE_NOTIFICATION_ID = 1002

    const val EXTRA_HOLIDAY_ID = "extra_holiday_id"
    private const val ALARM_REQUEST_CODE = 4201

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Нагадування про свята та бажання",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Сповіщення з переліком подарунків до найближчого свята"
            enableVibration(true)
        }

        val serviceChannel = NotificationChannel(
            CHANNEL_SERVICE,
            "Фоновий сервіс нагадувань",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Системний статус фонового сервісу очікування нагадування"
            setShowBadge(false)
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(serviceChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun buildServiceStatusNotification(context: Context, delaySeconds: Int): Notification {
        ensureChannels(context)
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_SERVICE)
            .setSmallIcon(R.drawable.ic_notification_gift)
            .setContentTitle("Сервіс «Список Бажань» активний")
            .setContentText("Нагадування надійде через $delaySeconds сек (можна закрити додаток)")
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    fun showNearestHolidayReminder(context: Context, holidayId: Long? = null): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val content = buildReminderPayload(context, holidayId)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            content.holidayId?.let { putExtra(EXTRA_HOLIDAY_ID, it) }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            REMINDER_NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification_gift)
            .setColor(content.accentColor)
            .setContentTitle(content.title)
            .setContentText(content.summary)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(content.title)
                    .bigText(content.expandedText)
            )
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_notification_gift,
                "Відкрити список",
                contentPendingIntent
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
        return true
    }

    fun scheduleAlarmFallback(context: Context, delayMillis: Long, holidayId: Long?) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            holidayId?.let { putExtra(EXTRA_HOLIDAY_ID, it) }
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + delayMillis.coerceAtLeast(1000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun cancelAlarmFallback(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun buildReminderPayload(context: Context, requestedHolidayId: Long?): ReminderPayload {
        val dbHelper = WishListDbHelper(context.applicationContext)
        return try {
            val repository = WishListRepository(dbHelper)
            val holidays = repository.getAllHolidays()
            val now = System.currentTimeMillis()
            val targetHoliday: Holiday? = when {
                requestedHolidayId != null -> holidays.firstOrNull { it.id == requestedHolidayId }
                else -> holidays.firstOrNull { it.targetDateMillis >= now - 86_400_000L }
                    ?: holidays.firstOrNull()
            }

            if (targetHoliday == null) {
                return ReminderPayload(
                    holidayId = null,
                    title = "Список Бажань чекає на нові ідеї",
                    summary = "Додайте найближче свято та перші подарунки",
                    expandedText = "Відкрийте додаток, щоб запланувати подарунки на свято.",
                    accentColor = 0xFFD94F4F.toInt()
                )
            }

            val pendingWishes = repository.getWishes(
                holidayId = targetHoliday.id,
                onlyPending = true
            )
            val stats = repository.getStats(targetHoliday.id)
            val countdown = FormatUtils.formatCountdownLabel(targetHoliday.targetDateMillis)

            val title = "${targetHoliday.name}: $countdown"
            val summary = if (pendingWishes.isEmpty()) {
                "Усі ${stats.totalCount} бажань до свята вже здійснено!"
            } else {
                "Активних бажань: ${pendingWishes.size} · Бюджет: ${FormatUtils.formatPrice(stats.remainingBudget)}"
            }

            val expandedBuilder = StringBuilder().apply {
                append("Дата свята: ${FormatUtils.formatDate(targetHoliday.targetDateMillis)}\n")
                if (pendingWishes.isEmpty()) {
                    append("Усі подарунки до цього свята вже підготовлені.")
                } else {
                    pendingWishes.take(4).forEach { wish ->
                        append("• ${wish.title} — ${FormatUtils.formatPrice(wish.price, wish.currency)}\n")
                    }
                    if (pendingWishes.size > 4) {
                        append("…та ще ${pendingWishes.size - 4} поз.\n")
                    }
                    append("Залишилось зібрати: ${FormatUtils.formatPrice(stats.remainingBudget)}")
                }
            }

            ReminderPayload(
                holidayId = targetHoliday.id,
                title = title,
                summary = summary,
                expandedText = expandedBuilder.toString().trim(),
                accentColor = targetHoliday.accentColorHex.toInt()
            )
        } finally {
            dbHelper.close()
        }
    }

    private data class ReminderPayload(
        val holidayId: Long?,
        val title: String,
        val summary: String,
        val expandedText: String,
        val accentColor: Int
    )
}
