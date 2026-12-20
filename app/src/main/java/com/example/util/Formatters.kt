package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val indianLocale: Locale = Locale.Builder().setLanguage("en").setRegion("IN").build()

fun formatInr(amount: Double, showDecimals: Boolean = false): String {
    val formatter = NumberFormat.getCurrencyInstance(indianLocale).apply {
        maximumFractionDigits = if (showDecimals) 2 else 0
        minimumFractionDigits = if (showDecimals && amount % 1.0 != 0.0) 2 else 0
    }
    val formatted = formatter.format(abs(amount))
    return if (amount < 0) "-$formatted" else formatted
}

fun formatInrExact(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(indianLocale).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    val formatted = formatter.format(abs(amount))
    return if (amount < 0) "-$formatted" else formatted
}

fun formatKm(km: Double): String =
    if (km % 1.0 == 0.0) "${km.toInt()} km" else String.format(indianLocale, "%.1f km", km)

fun formatHours(hours: Double): String {
    val totalMinutes = (hours * 60.0).roundToInt()
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun formatElapsedMillis(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val h = totalSeconds / 3600L
    val m = (totalSeconds % 3600L) / 60L
    val s = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", indianLocale)
    return sdf.format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM", indianLocale)
    return sdf.format(Date(millis))
}

fun formatDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", indianLocale)
    return sdf.format(Date(millis))
}

fun startOfDayMillis(millis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

fun isSameDay(millisA: Long, millisB: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = millisA }
    val c2 = Calendar.getInstance().apply { timeInMillis = millisB }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
        c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

fun isToday(millis: Long): Boolean {
    val start = startOfDayMillis()
    val end = start + 86_400_000L
    return millis in start until end
}

fun isWithinLastDays(millis: Long, days: Int): Boolean {
    val start = startOfDayMillis() - (days - 1) * 86_400_000L
    return millis >= start
}

fun isSameMonth(millis: Long, referenceMillis: Long = System.currentTimeMillis()): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = millis }
    val c2 = Calendar.getInstance().apply { timeInMillis = referenceMillis }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
        c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH)
}

fun isSameYear(millis: Long, referenceMillis: Long = System.currentTimeMillis()): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = millis }
    val c2 = Calendar.getInstance().apply { timeInMillis = referenceMillis }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
}
