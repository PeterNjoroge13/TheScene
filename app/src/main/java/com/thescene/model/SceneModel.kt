package com.thescene.model

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import java.util.concurrent.TimeUnit

/**
 * THE MODEL. The single place the app reads and writes data (rubric item 3).
 *
 * - Remote data (events) comes from an [EventStore] (Firebase, or demo mode).
 * - Local data (saved / followed / going / feed settings) comes from [LocalPrefs].
 *
 * Controllers (Activities) call these methods and register a listener with
 * [addListener] so they re-render whenever the data changes. Views never touch
 * Firebase or SharedPreferences directly.
 *
 * Initialized once in [com.thescene.SceneApp.onCreate].
 */
object SceneModel {

    private const val TAG = "SceneModel"

    /** Events that started up to this long ago still show in the feed (they may be ongoing). */
    private val ONGOING_GRACE_MS = TimeUnit.HOURS.toMillis(2)

    private lateinit var prefs: LocalPrefs
    private lateinit var store: EventStore

    private var events: List<Event> = emptyList()
    private val listeners = mutableSetOf<() -> Unit>()

    /** False until the first batch of events arrives (drives the feed's ProgressBar). */
    var hasLoaded = false
        private set

    val isRemote: Boolean get() = store.isRemote

    fun init(context: Context) {
        if (::store.isInitialized) return
        prefs = LocalPrefs(context.applicationContext)
        store = if (FirebaseApp.getApps(context).isNotEmpty()) {
            FirebaseEventStore()
        } else {
            Log.w(TAG, "No google-services.json found - running in offline DEMO mode")
            DemoEventStore()
        }
        store.listen { newEvents ->
            events = newEvents
            hasLoaded = true
            notifyListeners()
        }
    }

    // ---- Observers ---------------------------------------------------------------

    fun addListener(listener: () -> Unit) { listeners += listener }
    fun removeListener(listener: () -> Unit) { listeners -= listener }
    private fun notifyListeners() = listeners.toList().forEach { it() }

    // ---- Reading events ----------------------------------------------------------

    fun getEvent(id: String): Event? = events.firstOrNull { it.id == id }

    /** Events for the feed, using the saved filter and days-ahead window, soonest first. */
    fun feedEvents(now: Long = System.currentTimeMillis()): List<Event> {
        val upcoming = events.filter { it.startTime >= now - ONGOING_GRACE_MS }
        val windowEnd = now + TimeUnit.DAYS.toMillis(daysAhead.toLong())
        val result = when (feedFilter) {
            FeedFilter.ALL -> upcoming.filter { it.startTime <= windowEnd }
            FeedFilter.FOLLOWING -> upcoming.filter { it.startTime <= windowEnd && it.orgName in prefs.followedOrgs }
            // Saved ignores the window: you want to see everything you saved.
            FeedFilter.SAVED -> upcoming.filter { it.id in prefs.savedEventIds }
        }
        return result.sortedBy { it.startTime }
    }

    /** Every org that has posted at least one event, alphabetically. */
    fun allOrgs(): List<String> = events.map { it.orgName }.filter { it.isNotBlank() }.distinct().sorted()

    // ---- Feed settings (local) ---------------------------------------------------

    var daysAhead: Int
        get() = prefs.daysAhead
        set(value) { prefs.daysAhead = value; notifyListeners() }

    var feedFilter: FeedFilter
        get() = prefs.feedFilter
        set(value) { prefs.feedFilter = value; notifyListeners() }

    val lastOrgName: String get() = prefs.lastOrgName

    // ---- Saved / followed / going (local) ----------------------------------------

    fun isSaved(eventId: String) = eventId in prefs.savedEventIds

    fun toggleSaved(eventId: String): Boolean {
        val saved = prefs.savedEventIds.toMutableSet()
        val nowSaved = if (eventId in saved) { saved -= eventId; false } else { saved += eventId; true }
        prefs.savedEventIds = saved
        notifyListeners()
        return nowSaved
    }

    fun isFollowing(orgName: String) = orgName in prefs.followedOrgs

    fun toggleFollow(orgName: String): Boolean {
        val followed = prefs.followedOrgs.toMutableSet()
        val nowFollowing = if (orgName in followed) { followed -= orgName; false } else { followed += orgName; true }
        prefs.followedOrgs = followed
        notifyListeners()
        return nowFollowing
    }

    fun isGoing(eventId: String) = eventId in prefs.goingEventIds

    /** Toggles "I'm going": updates the local flag and the shared remote counter. */
    fun toggleGoing(eventId: String): Boolean {
        val going = prefs.goingEventIds.toMutableSet()
        val nowGoing = eventId !in going
        if (nowGoing) going += eventId else going -= eventId
        prefs.goingEventIds = going
        store.changeGoingCount(eventId, if (nowGoing) 1 else -1)
        notifyListeners()
        return nowGoing
    }

    // ---- Writing events (remote) -------------------------------------------------

    /** Posts a new event for everyone and remembers the org name for next time. */
    fun postEvent(event: Event): String {
        prefs.lastOrgName = event.orgName
        return store.add(event.copy(createdAt = System.currentTimeMillis(), goingCount = 0))
    }

    /** Uploads [SeedData] so a fresh Firebase database has something to show in a demo. */
    fun loadDemoEvents() {
        SeedData.events().forEach { store.add(it.copy(id = "")) }
    }
}
