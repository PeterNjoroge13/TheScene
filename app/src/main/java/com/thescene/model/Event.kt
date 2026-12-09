package com.thescene.model

/**
 * One campus event. Stored remotely in Firebase Realtime Database under /events/{id}.
 *
 * Every property is a `var` with a default value so Firebase can build it with the
 * no-arg constructor and fill fields through setters. Don't change them to `val`.
 */
data class Event(
    var id: String = "",
    var title: String = "",
    var orgName: String = "",
    var description: String = "",
    var location: String = "",
    var category: String = Category.SOCIAL.name,
    /** Start time, epoch millis. */
    var startTime: Long = 0L,
    var durationMinutes: Int = 60,
    var freeFood: Boolean = false,
    /** Crowd-sourced count of people who tapped "I'm going". */
    var goingCount: Int = 0,
    var createdAt: Long = 0L,
) {
    val endTime: Long get() = startTime + durationMinutes * 60_000L

    /** Firebase stores the enum as a String; this reads it back safely. */
    fun categoryEnum(): Category = Category.fromName(category)
}
