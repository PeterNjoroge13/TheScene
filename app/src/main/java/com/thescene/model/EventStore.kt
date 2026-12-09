package com.thescene.model

/**
 * REMOTE persistent data source for events. [FirebaseEventStore] is the real one;
 * [DemoEventStore] keeps the app usable before Firebase is configured.
 */
interface EventStore {
    /** Start listening; [onChange] is called with the full event list on every change. */
    fun listen(onChange: (List<Event>) -> Unit)

    /** Saves a new event and returns its generated id. */
    fun add(event: Event): String

    /** Atomically adds [delta] (+1 / -1) to an event's goingCount. */
    fun changeGoingCount(eventId: String, delta: Int)

    /** True when data is really shared through the cloud (false in demo mode). */
    val isRemote: Boolean
}
