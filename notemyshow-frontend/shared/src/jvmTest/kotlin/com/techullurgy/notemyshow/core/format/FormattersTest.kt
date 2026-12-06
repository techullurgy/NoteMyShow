package com.techullurgy.notemyshow.core.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class FormattersTest {

    @Test
    fun moneyDropsPaiseWhenWhole() {
        assertEquals("₹0", Formatters.money(0))
        assertEquals("₹450", Formatters.money(45_000))
        assertEquals("₹999", Formatters.money(99_900))
    }

    @Test
    fun moneyKeepsTwoDigitPaise() {
        assertEquals("₹0.05", Formatters.money(5))
        assertEquals("₹4.50", Formatters.money(450))
        assertEquals("₹1,000.99", Formatters.money(100_099))
    }

    @Test
    fun moneyUsesIndianDigitGrouping() {
        assertEquals("₹1,000", Formatters.money(100_000))
        assertEquals("₹1,00,000", Formatters.money(10_000_000))
        assertEquals("₹12,34,56,789", Formatters.money(123_456_789_00))
    }

    @Test
    fun moneyPrefixesOtherCurrencyCodes() {
        assertEquals("USD 12.30", Formatters.money(1_230, "USD"))
    }

    @Test
    fun timeUsesTwelveHourClockWithPaddedHours() {
        assertEquals("12:00 AM", Formatters.time(LocalDateTime(2026, 1, 1, 0, 0)))
        assertEquals("09:05 AM", Formatters.time(LocalDateTime(2026, 1, 1, 9, 5)))
        assertEquals("11:59 AM", Formatters.time(LocalDateTime(2026, 1, 1, 11, 59)))
        assertEquals("12:00 PM", Formatters.time(LocalDateTime(2026, 1, 1, 12, 0)))
        assertEquals("11:59 PM", Formatters.time(LocalDateTime(2026, 1, 1, 23, 59)))
    }

    @Test
    fun timeFromInstantHonoursTheZone() {
        val instant = Instant.parse("2026-12-05T10:30:00Z")
        assertEquals("10:30 AM", Formatters.time(instant, TimeZone.UTC))
        assertEquals("04:00 PM", Formatters.time(instant, TimeZone.of("Asia/Kolkata")))
    }

    @Test
    fun calendarLabels() {
        val date = LocalDate(2026, 12, 5)
        assertEquals("Sat", Formatters.weekday(date))
        assertEquals("Dec", Formatters.monthShort(date))
        assertEquals("5 Dec", Formatters.dayMonth(date))
    }

    @Test
    fun durationSplitsHoursAndMinutes() {
        assertEquals("0h 0m", Formatters.duration(0))
        assertEquals("0h 59m", Formatters.duration(59))
        assertEquals("1h 0m", Formatters.duration(60))
        assertEquals("2h 15m", Formatters.duration(135))
    }

    @Test
    fun votesAreCompactAndTruncated() {
        assertEquals("0", Formatters.votes(0))
        assertEquals("999", Formatters.votes(999))
        assertEquals("1K", Formatters.votes(1_000))
        assertEquals("1.2K", Formatters.votes(1_250))
        assertEquals("1.9K", Formatters.votes(1_999))
        assertEquals("999.9K", Formatters.votes(999_999))
        assertEquals("1M", Formatters.votes(1_000_000))
        assertEquals("2.5M", Formatters.votes(2_550_000))
    }

    @Test
    fun negativeVotesNeverRenderAsNegative() {
        assertEquals("0", Formatters.votes(-5))
    }

    @Test
    fun clockTodayIsTheLocalDateOfNow() {
        val instant = Instant.parse("2026-12-05T23:30:00Z")
        val clock = object : AppClock { override fun now() = instant }
        assertEquals(instant.toLocalDateTime(TimeZone.currentSystemDefault()).date, clock.today())
    }
}
