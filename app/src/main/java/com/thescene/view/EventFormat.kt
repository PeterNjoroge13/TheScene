package com.thescene.view

import com.thescene.model.Event
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Turns Event timestamps into the strings the screens show. View-only helpers. */
object EventFormat {
    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val time = DateTimeFormatter.ofPattern("h:mm a")
    private val longDate = DateTimeFormatter.ofPattern("EEEE, MMM d")
    private val month = DateTimeFormatter.ofPattern("MMM")
    private val day = DateTimeFormatter.ofPattern("d")

    private fun zoned(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone)

    fun monthBadge(e: Event): String = zoned(e.startTime).format(month).uppercase()
    fun dayBadge(e: Event): String = zoned(e.startTime).format(day)

    /** "Today · 7:00 PM", "Tomorrow · 8:00 PM", "Saturday, Dec 12 · 1:00 PM" */
    fun whenShort(e: Event): String {
        val start = zoned(e.startTime)
        val today = LocalDate.now(zone)
        val dayLabel = when (start.toLocalDate()) {
            today -> "Today"
            today.plusDays(1) -> "Tomorrow"
            else -> start.format(longDate)
        }
        return "$dayLabel · ${start.format(time)}"
    }

    /** "Saturday, Dec 12 · 1:00 PM – 3:00 PM" */
    fun whenLong(e: Event): String {
        val start = zoned(e.startTime)
        val end = zoned(e.endTime)
        return "${start.format(longDate)} · ${start.format(time)} – ${end.format(time)}"
    }
}
