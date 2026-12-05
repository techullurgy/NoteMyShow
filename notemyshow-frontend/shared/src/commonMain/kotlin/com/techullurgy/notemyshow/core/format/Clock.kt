package com.techullurgy.notemyshow.core.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

/** Injectable time source so ViewModels stay deterministic in tests. */
interface AppClock {
    fun now(): Instant
    fun today(): LocalDate = now().toLocalDateTime(TimeZone.currentSystemDefault()).date
}

object SystemAppClock : AppClock {
    override fun now(): Instant = Clock.System.now()
}
