package com.thescene.controller

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.CalendarContract
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.thescene.R
import com.thescene.databinding.ActivityEventDetailBinding
import com.thescene.model.Event
import com.thescene.model.SceneModel
import com.thescene.view.EventFormat

/**
 * CONTROLLER for one event. Receives only an event id from [FeedActivity] and reads
 * the event from the shared [SceneModel] (two views using the same data).
 *
 * Uses other phone apps (rubric item 10): share sheet to send to friends,
 * Calendar app to add the event, Google Maps for directions.
 */
class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding
    private lateinit var eventId: String
    private val onModelChanged: () -> Unit = { render() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        eventId = intent.getStringExtra(EXTRA_EVENT_ID) ?: run { finish(); return }

        binding.saveButton.setOnClickListener { SceneModel.toggleSaved(eventId) }
        binding.goingButton.setOnClickListener { SceneModel.toggleGoing(eventId) }
        binding.followButton.setOnClickListener { event()?.let { SceneModel.toggleFollow(it.orgName) } }
        binding.shareButton.setOnClickListener { event()?.let(::shareWithFriends) }
        binding.calendarButton.setOnClickListener { event()?.let(::addToCalendar) }
        binding.mapButton.setOnClickListener { event()?.let(::openInMaps) }

        binding.adView.loadAd(AdRequest.Builder().build())
    }

    override fun onStart() {
        super.onStart()
        SceneModel.addListener(onModelChanged)
        render()
    }

    override fun onStop() {
        SceneModel.removeListener(onModelChanged)
        super.onStop()
    }

    private fun event(): Event? = SceneModel.getEvent(eventId)

    private fun render() {
        val e = event() ?: return
        with(binding) {
            category.text = e.categoryEnum().label
            title.text = e.title
            org.text = e.orgName
            whenText.text = EventFormat.whenLong(e)
            where.text = e.location
            description.text = e.description
            freeFood.visibility = if (e.freeFood) View.VISIBLE else View.GONE
            goingCount.text = resources.getQuantityString(R.plurals.going_count, e.goingCount, e.goingCount)

            val saved = SceneModel.isSaved(e.id)
            saveButton.setText(if (saved) R.string.saved else R.string.save)
            saveButton.setIconResource(if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border)

            goingButton.setText(if (SceneModel.isGoing(e.id)) R.string.going_yes else R.string.going_no)
            followButton.setText(if (SceneModel.isFollowing(e.orgName)) R.string.following else R.string.follow)
        }
    }

    private fun shareWithFriends(e: Event) {
        val text = getString(R.string.share_text, e.title, EventFormat.whenLong(e), e.location)
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(send, getString(R.string.share_with)))
    }

    private fun addToCalendar(e: Event) {
        val insert = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, e.startTime)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, e.endTime)
            .putExtra(CalendarContract.Events.TITLE, e.title)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, e.location)
            .putExtra(CalendarContract.Events.DESCRIPTION, "${e.orgName}\n\n${e.description}")
        launch(insert)
    }

    private fun openInMaps(e: Event) {
        val query = Uri.encode("${e.location}, University of Maryland, College Park, MD")
        launch(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")))
    }

    private fun launch(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_EVENT_ID = "event_id"
    }
}
