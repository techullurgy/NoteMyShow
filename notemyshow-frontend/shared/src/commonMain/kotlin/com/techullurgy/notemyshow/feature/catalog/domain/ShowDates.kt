package com.techullurgy.notemyshow.feature.catalog.domain

import com.techullurgy.notemyshow.core.format.AppClock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Bookable window shown in date strips: today + the next [days] - 1 days. */
class GetBookableDatesUseCase(private val clock: AppClock, private val days: Int = 7) {
    operator fun invoke(): List<LocalDate> {
        val today = clock.today()
        return List(days) { today.plus(DatePeriod(days = it)) }
    }
}
