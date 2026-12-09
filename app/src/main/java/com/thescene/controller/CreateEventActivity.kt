package com.thescene.controller

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.thescene.R
import com.thescene.databinding.ActivityCreateEventBinding
import com.thescene.model.Category
import com.thescene.model.Event
import com.thescene.model.SceneModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * CONTROLLER for posting an event ("post in a minute").
 * CalendarView (new GUI component + listener) picks the date; TimePicker picks the time.
 * Writes go through [SceneModel.postEvent] to Firebase.
 */
class CreateEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEventBinding
    private var selectedDate: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEventBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.orgInput.setText(SceneModel.lastOrgName)

        binding.categorySpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, Category.entries.map { it.label }
        )

        binding.calendar.minDate = System.currentTimeMillis() - 1000
        binding.calendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = LocalDate.of(year, month + 1, dayOfMonth) // CalendarView months are 0-based
            updateDateLabel()
        }
        updateDateLabel()

        binding.timePicker.hour = 19
        binding.timePicker.minute = 0

        binding.postButton.setOnClickListener { post() }
    }

    private fun updateDateLabel() {
        binding.dateLabel.text = getString(
            R.string.selected_date,
            selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMM d"))
        )
    }

    private fun post() {
        val title = binding.titleInput.text.toString().trim()
        val org = binding.orgInput.text.toString().trim()
        val location = binding.locationInput.text.toString().trim()

        binding.titleLayout.error = if (title.isEmpty()) getString(R.string.required) else null
        binding.orgLayout.error = if (org.isEmpty()) getString(R.string.required) else null
        binding.locationLayout.error = if (location.isEmpty()) getString(R.string.required) else null
        if (title.isEmpty() || org.isEmpty() || location.isEmpty()) return

        val start = selectedDate
            .atTime(LocalTime.of(binding.timePicker.hour, binding.timePicker.minute))
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (start < System.currentTimeMillis()) {
            Toast.makeText(this, R.string.past_time, Toast.LENGTH_SHORT).show()
            return
        }

        val duration = binding.durationInput.text.toString().toIntOrNull()?.takeIf { it > 0 } ?: 60

        SceneModel.postEvent(
            Event(
                title = title,
                orgName = org,
                description = binding.descriptionInput.text.toString().trim(),
                location = location,
                category = Category.entries[binding.categorySpinner.selectedItemPosition].name,
                startTime = start,
                durationMinutes = duration,
                freeFood = binding.freeFoodSwitch.isChecked,
            )
        )
        Toast.makeText(this, R.string.posted, Toast.LENGTH_SHORT).show()
        finish()
    }
}
