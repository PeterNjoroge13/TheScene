package com.thescene.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.thescene.R
import com.thescene.databinding.ItemEventBinding
import com.thescene.model.Event

/**
 * VIEW: renders event cards in the feed. It knows nothing about Firebase or prefs;
 * the controller hands it events plus [isSaved] and reacts to the two callbacks.
 */
class EventAdapter(
    private val isSaved: (String) -> Boolean,
    private val onClick: (Event) -> Unit,
    private val onSaveClick: (Event) -> Unit,
) : RecyclerView.Adapter<EventAdapter.Holder>() {

    private var events: List<Event> = emptyList()

    /** Replaces the list. Saved-state changes don't alter the Event, so redraw everything. */
    @android.annotation.SuppressLint("NotifyDataSetChanged")
    fun update(newEvents: List<Event>) {
        events = newEvents
        notifyDataSetChanged()
    }

    override fun getItemCount() = events.size

    class Holder(val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val e = events[position]
        with(holder.binding) {
            month.text = EventFormat.monthBadge(e)
            day.text = EventFormat.dayBadge(e)
            title.text = e.title
            org.text = e.orgName
            whenText.text = EventFormat.whenShort(e)
            where.text = e.location
            category.text = e.categoryEnum().label
            freeFood.visibility = if (e.freeFood) View.VISIBLE else View.GONE
            going.text = root.context.resources.getQuantityString(R.plurals.going_count, e.goingCount, e.goingCount)
            save.setImageResource(if (isSaved(e.id)) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border)
            root.setOnClickListener { onClick(e) }
            save.setOnClickListener { onSaveClick(e) }
        }
    }
}
