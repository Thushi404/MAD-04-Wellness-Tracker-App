package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.sliit.habitapp.data.SleepEntry
import java.text.SimpleDateFormat
import java.util.*

class SleepAdapter(
    private val sleepEntries: List<SleepEntry>,
    private val onSleepEntryClick: (SleepEntry) -> Unit,
    private val onSleepEntryDelete: (SleepEntry) -> Unit
) : RecyclerView.Adapter<SleepAdapter.SleepViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SleepViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sleep_entry, parent, false)
        return SleepViewHolder(view)
    }

    override fun onBindViewHolder(holder: SleepViewHolder, position: Int) {
        val sleepEntry = sleepEntries[position]
        holder.bind(sleepEntry)
    }

    override fun getItemCount(): Int = sleepEntries.size

    inner class SleepViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val sleepCard: MaterialCardView = itemView.findViewById(R.id.sleepCard)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvBedtime: TextView = itemView.findViewById(R.id.tvBedtime)
        private val tvWakeTime: TextView = itemView.findViewById(R.id.tvWakeTime)
        private val tvSleepHours: TextView = itemView.findViewById(R.id.tvSleepHours)
        private val ratingQuality: RatingBar = itemView.findViewById(R.id.ratingQuality)
        private val tvNotes: TextView = itemView.findViewById(R.id.tvNotes)
        private val tvSleepScore: TextView = itemView.findViewById(R.id.tvSleepScore)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(sleepEntry: SleepEntry) {
            tvDate.text = formatDate(sleepEntry.date)
            tvBedtime.text = "Bedtime: ${sleepEntry.bedtime}"
            tvWakeTime.text = "Wake: ${sleepEntry.wakeTime}"
            tvSleepHours.text = "${String.format("%.1f", sleepEntry.totalSleepHours)} hours"
            ratingQuality.rating = sleepEntry.sleepQuality.toFloat()
            tvNotes.text = sleepEntry.notes.ifEmpty { "No notes" }
            
            // Calculate and display sleep score
            val sleepScore = calculateSleepScore(sleepEntry.totalSleepHours)
            tvSleepScore.text = "$sleepScore/100"
            
            // Set card color based on sleep quality
            val cardColor = when {
                sleepScore >= 90 -> R.color.wellness_success_light
                sleepScore >= 70 -> R.color.wellness_info_light
                sleepScore >= 50 -> R.color.wellness_warning_light
                else -> R.color.wellness_error_light
            }
            sleepCard.setCardBackgroundColor(ContextCompat.getColor(itemView.context, cardColor))
            
            // Set click listeners
            sleepCard.setOnClickListener {
                onSleepEntryClick(sleepEntry)
            }
            
            btnDelete.setOnClickListener {
                android.util.Log.d("SleepAdapter", "Delete button clicked for sleep entry: ${sleepEntry.id}")
                onSleepEntryDelete(sleepEntry)
            }
        }

        private fun formatDate(dateStr: String): String {
            return try {
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val displayFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                val date = dateFormat.parse(dateStr)
                displayFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateStr
            }
        }

        private fun calculateSleepScore(sleepHours: Double): Int {
            return when {
                sleepHours >= 8.0 -> 100
                sleepHours >= 7.5 -> 90
                sleepHours >= 7.0 -> 80
                sleepHours >= 6.5 -> 70
                sleepHours >= 6.0 -> 60
                sleepHours >= 5.5 -> 50
                sleepHours >= 5.0 -> 40
                sleepHours >= 4.5 -> 30
                sleepHours >= 4.0 -> 20
                else -> 10
            }
        }
    }
}
