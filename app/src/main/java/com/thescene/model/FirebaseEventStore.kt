package com.thescene.model

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener

/** Firebase Realtime Database implementation. Data lives under /events/{pushId}. */
class FirebaseEventStore : EventStore {

    private val eventsRef = FirebaseDatabase.getInstance().getReference(EVENTS_PATH)

    override val isRemote = true

    override fun listen(onChange: (List<Event>) -> Unit) {
        eventsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = snapshot.children.mapNotNull { child ->
                    child.getValue(Event::class.java)?.also { it.id = child.key ?: it.id }
                }
                onChange(events)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Firebase read cancelled: ${error.message}")
            }
        })
    }

    override fun add(event: Event): String {
        val key = eventsRef.push().key ?: error("Firebase could not generate a key")
        eventsRef.child(key).setValue(event.copy(id = key))
        return key
    }

    override fun changeGoingCount(eventId: String, delta: Int) {
        eventsRef.child(eventId).child("goingCount").runTransaction(object : Transaction.Handler {
            override fun doTransaction(current: MutableData): Transaction.Result {
                val count = current.getValue(Int::class.java) ?: 0
                current.value = (count + delta).coerceAtLeast(0)
                return Transaction.success(current)
            }

            override fun onComplete(error: DatabaseError?, committed: Boolean, data: DataSnapshot?) {
                if (error != null) Log.w(TAG, "goingCount update failed: ${error.message}")
            }
        })
    }

    companion object {
        private const val TAG = "FirebaseEventStore"
        const val EVENTS_PATH = "events"
    }
}
