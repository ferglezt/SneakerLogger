package com.fernando.gonzalez.upiicsa.sneakerlogger.util

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

fun LocalDate.toEpochMillisUtc(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

fun Long.toLocalDateFromEpochMillisUtc(): LocalDate =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date

/** Formats a [LocalDate] as DD/MM/YYYY. */
fun LocalDate.toDisplayString(): String {
    val dayString = day.toString().padStart(2, '0')
    val monthString = month.number.toString().padStart(2, '0')
    return "$dayString/$monthString/$year"
}
