package com.thescene.model

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * LOCAL persistent data (SharedPreferences). Everything here belongs to this one
 * phone/user and never goes to Firebase.
 *
 * Only [SceneModel] should touch this class; controllers go through the model.
 */
class LocalPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var savedEventIds: Set<String>
        get() = prefs.getStringSet(KEY_SAVED, emptySet())!!.toSet()
        set(value) = prefs.edit { putStringSet(KEY_SAVED, value) }

    var followedOrgs: Set<String>
        get() = prefs.getStringSet(KEY_FOLLOWED, emptySet())!!.toSet()
        set(value) = prefs.edit { putStringSet(KEY_FOLLOWED, value) }

    /** Events this user already counted themselves in for, so they can't double-count. */
    var goingEventIds: Set<String>
        get() = prefs.getStringSet(KEY_GOING, emptySet())!!.toSet()
        set(value) = prefs.edit { putStringSet(KEY_GOING, value) }

    /** How far ahead the feed looks, in days. Driven by the SeekBar on the feed. */
    var daysAhead: Int
        get() = prefs.getInt(KEY_DAYS_AHEAD, DEFAULT_DAYS_AHEAD)
        set(value) = prefs.edit { putInt(KEY_DAYS_AHEAD, value) }

    var feedFilter: FeedFilter
        get() = runCatching {
            FeedFilter.valueOf(prefs.getString(KEY_FILTER, FeedFilter.ALL.name)!!)
        }.getOrDefault(FeedFilter.ALL)
        set(value) = prefs.edit { putString(KEY_FILTER, value.name) }

    /** Pre-fills the org field on the create screen so posting takes seconds. */
    var lastOrgName: String
        get() = prefs.getString(KEY_LAST_ORG, "")!!
        set(value) = prefs.edit { putString(KEY_LAST_ORG, value) }

    companion object {
        private const val FILE_NAME = "the_scene_prefs"
        private const val KEY_SAVED = "saved_event_ids"
        private const val KEY_FOLLOWED = "followed_orgs"
        private const val KEY_GOING = "going_event_ids"
        private const val KEY_DAYS_AHEAD = "days_ahead"
        private const val KEY_FILTER = "feed_filter"
        private const val KEY_LAST_ORG = "last_org_name"
        const val DEFAULT_DAYS_AHEAD = 7
    }
}
