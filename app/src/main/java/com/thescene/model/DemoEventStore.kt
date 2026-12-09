package com.thescene.model

import java.util.UUID

/**
 * In-memory store used when app/google-services.json is missing. Nothing is shared
 * or kept after the app closes. It exists so the UI can be built and demoed before
 * Firebase is set up; the graded build must use [FirebaseEventStore].
 */
class DemoEventStore : EventStore {

    private val events = SeedData.events().toMutableList()
    private var listener: ((List<Event>) -> Unit)? = null

    override val isRemote = false

    override fun listen(onChange: (List<Event>) -> Unit) {
        listener = onChange
        onChange(events.toList())
    }

    override fun add(event: Event): String {
        val id = UUID.randomUUID().toString()
        events += event.copy(id = id)
        listener?.invoke(events.toList())
        return id
    }

    override fun changeGoingCount(eventId: String, delta: Int) {
        val index = events.indexOfFirst { it.id == eventId }
        if (index < 0) return
        val e = events[index]
        events[index] = e.copy(goingCount = (e.goingCount + delta).coerceAtLeast(0))
        listener?.invoke(events.toList())
    }
}
