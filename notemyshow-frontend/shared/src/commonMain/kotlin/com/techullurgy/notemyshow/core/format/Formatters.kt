package com.techullurgy.notemyshow.core.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

object Formatters {

    /** Formats minor units as a rupee amount, dropping paise when whole: 45000 -> "₹450". */
    fun money(minor: Long, currency: String = "INR"): String {
        val symbol = if (currency == "INR") "₹" else "$currency "
        val major = minor / 100
        val paise = (minor % 100).toInt()
        val grouped = groupIndian(major)
        return if (paise == 0) "$symbol$grouped" else "$symbol$grouped.${paise.toString().padStart(2, '0')}"
    }

    fun time(instant: Instant, zone: TimeZone = TimeZone.currentSystemDefault()): String =
        time(instant.toLocalDateTime(zone))

    fun time(dateTime: LocalDateTime): String {
        val hour12 = (dateTime.hour % 12).let { if (it == 0) 12 else it }
        val minute = dateTime.minute.toString().padStart(2, '0')
        val suffix = if (dateTime.hour < 12) "AM" else "PM"
        return "${hour12.toString().padStart(2, '0')}:$minute $suffix"
    }

    fun weekday(date: LocalDate): String = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }

    fun monthShort(date: LocalDate): String = date.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }

    fun dayMonth(date: LocalDate): String = "${date.day} ${monthShort(date)}"

    fun duration(minutes: Int): String = "${minutes / 60}h ${minutes % 60}m"

    /** Compact vote count, truncated to one decimal: 1_250 -> "1.2K", 2_000_000 -> "2M". */
    fun votes(count: Long): String = when {
        count >= 1_000_000 -> oneDecimal(count / 100_000) + "M"
        count >= 1_000 -> oneDecimal(count / 100) + "K"
        else -> count.coerceAtLeast(0).toString()
    }

    private fun oneDecimal(tenths: Long): String =
        if (tenths % 10 == 0L) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"

    private fun groupIndian(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val last3 = digits.takeLast(3)
        val rest = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        return "$rest,$last3"
    }
}
