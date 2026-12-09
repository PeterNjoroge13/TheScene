package com.thescene.controller

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.thescene.R
import com.thescene.databinding.ActivityFeedBinding
import com.thescene.model.Event
import com.thescene.model.FeedFilter
import com.thescene.model.SceneModel
import com.thescene.view.EventAdapter

/**
 * CONTROLLER for the home feed (launcher screen).
 * - Chips switch between All / Following / Saved (persisted locally).
 * - SeekBar sets how many days ahead to show (new GUI component + listener, persisted locally).
 * - Tapping a card opens [EventDetailActivity] with the event id (shared Model data).
 */
class FeedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFeedBinding
    private lateinit var adapter: EventAdapter
    private val onModelChanged: () -> Unit = { render() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFeedBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        adapter = EventAdapter(
            isSaved = SceneModel::isSaved,
            onClick = ::openDetail,
            onSaveClick = { e ->
                val saved = SceneModel.toggleSaved(e.id)
                Toast.makeText(this, if (saved) R.string.saved_toast else R.string.unsaved_toast, Toast.LENGTH_SHORT).show()
            },
        )
        binding.eventList.adapter = adapter

        setUpFilterChips()
        setUpDaysSeekBar()

        binding.createButton.setOnClickListener {
            startActivity(Intent(this, CreateEventActivity::class.java))
        }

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

    private fun setUpFilterChips() {
        val chipFor = mapOf(
            FeedFilter.ALL to R.id.chip_all,
            FeedFilter.FOLLOWING to R.id.chip_following,
            FeedFilter.SAVED to R.id.chip_saved,
        )
        binding.filterChips.check(chipFor.getValue(SceneModel.feedFilter))
        binding.filterChips.setOnCheckedStateChangeListener { _, checkedIds ->
            val id = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            SceneModel.feedFilter = chipFor.entries.first { it.value == id }.key
        }
    }

    private fun setUpDaysSeekBar() {
        // SeekBar progress 0..29 maps to 1..30 days.
        binding.daysSeekBar.max = MAX_DAYS - 1
        binding.daysSeekBar.progress = SceneModel.daysAhead - 1
        binding.daysSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) SceneModel.daysAhead = progress + 1
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    private fun render() {
        val filter = SceneModel.feedFilter
        val days = SceneModel.daysAhead
        binding.daysLabel.text = resources.getQuantityString(R.plurals.next_days, days, days)
        binding.daysRow.visibility = if (filter == FeedFilter.SAVED) View.GONE else View.VISIBLE

        val events = SceneModel.feedEvents()
        adapter.update(events)

        binding.progress.visibility = if (SceneModel.hasLoaded) View.GONE else View.VISIBLE
        binding.emptyText.visibility =
            if (SceneModel.hasLoaded && events.isEmpty()) View.VISIBLE else View.GONE
        binding.emptyText.setText(
            when (filter) {
                FeedFilter.ALL -> R.string.empty_all
                FeedFilter.FOLLOWING -> R.string.empty_following
                FeedFilter.SAVED -> R.string.empty_saved
            }
        )
        supportActionBar?.subtitle = if (SceneModel.isRemote) null else getString(R.string.demo_mode)
    }

    private fun openDetail(event: Event) {
        startActivity(
            Intent(this, EventDetailActivity::class.java)
                .putExtra(EventDetailActivity.EXTRA_EVENT_ID, event.id)
        )
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.feed, menu)
        menu.findItem(R.id.action_load_demo).isVisible = SceneModel.isRemote
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_load_demo -> {
            SceneModel.loadDemoEvents()
            Toast.makeText(this, R.string.demo_loaded, Toast.LENGTH_SHORT).show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        private const val MAX_DAYS = 30
    }
}
