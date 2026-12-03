package com.example.newproj.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

object FormatUtils {
    private val uaLocale: Locale = Locale.forLanguageTag("uk-UA")

    private val priceFormatter = DecimalFormat("#,##0.##", DecimalFormatSymbols(uaLocale).apply {
        groupingSeparator = ' '
        decimalSeparator = ','
    })

    private val dateFormatter = SimpleDateFormat("d MMMM yyyy", uaLocale)
    private val shortDateFormatter = SimpleDateFormat("d MMM", uaLocale)

    fun formatPrice(amount: Double, currency: String = "₴"): String {
        return "${priceFormatter.format(amount)} $currency"
    }

    fun formatDate(millis: Long): String = dateFormatter.format(Date(millis))

    fun formatShortDate(millis: Long): String = shortDateFormatter.format(Date(millis))

    fun daysUntil(targetDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val startOfToday = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val startOfTarget = Calendar.getInstance().apply {
            timeInMillis = targetDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val diffMillis = startOfTarget - startOfToday
        return ceil(diffMillis / 86_400_000.0).toInt()
    }

    fun formatCountdownLabel(targetDateMillis: Long): String {
        val days = daysUntil(targetDateMillis)
        return when {
            days < 0 -> "Свято вже минуло"
            days == 0 -> "Вже сьогодні!"
            days == 1 -> "Залишився 1 день"
            days % 100 in 11..14 -> "Залишилось $days днів"
            days % 10 == 1 -> "Залишився $days день"
            days % 10 in 2..4 -> "Залишилось $days дні"
            else -> "Залишилось $days днів"
        }
    }

    fun formatDaysShort(targetDateMillis: Long): String {
        val days = daysUntil(targetDateMillis)
        return when {
            days < 0 -> "минуло"
            days == 0 -> "сьогодні"
            days == 1 -> "1 д."
            else -> "$days д."
        }
    }
}
