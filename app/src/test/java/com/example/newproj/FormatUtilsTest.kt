package com.example.newproj

import com.example.newproj.ui.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class FormatUtilsTest {

    @Test
    fun formatPrice_formatsWholeAndFractionalAmounts() {
        assertEquals("2 500 ₴", FormatUtils.formatPrice(2500.0))
        assertEquals("99,5 ₴", FormatUtils.formatPrice(99.5))
    }

    @Test
    fun daysUntil_calculatesExactCalendarDayDifference() {
        val base = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 3, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val target = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals(22, FormatUtils.daysUntil(target, base))
    }
}
