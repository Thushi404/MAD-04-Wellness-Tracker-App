package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.sliit.habitapp.data.ExerciseEntry
import java.text.SimpleDateFormat
import java.util.*

class ExerciseAdapter(
    private val exerciseEntries: List<ExerciseEntry>,
    private val onExerciseEntryClick: (ExerciseEntry) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise_entry, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exerciseEntry = exerciseEntries[position]
        holder.bind(exerciseEntry)
    }

    override fun getItemCount(): Int = exerciseEntries.size

    inner class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val exerciseCard: MaterialCardView = itemView.findViewById(R.id.exerciseCard)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvExerciseType: TextView = itemView.findViewById(R.id.tvExerciseType)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        private val tvIntensity: TextView = itemView.findViewById(R.id.tvIntensity)
        private val tvCalories: TextView = itemView.findViewById(R.id.tvCalories)
        private val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
        private val ratingMood: RatingBar = itemView.findViewById(R.id.ratingMood)
        private val tvNotes: TextView = itemView.findViewById(R.id.tvNotes)

        fun bind(exerciseEntry: ExerciseEntry) {
            tvDate.text = formatDate(exerciseEntry.date)
            tvExerciseType.text = exerciseEntry.exerciseType.displayName
            tvDuration.text = "${exerciseEntry.duration} minutes"
            tvIntensity.text = "Intensity: ${exerciseEntry.intensity.displayName}"
            
            // Calories (optional)
            tvCalories.text = if (exerciseEntry.caloriesBurned != null) {
                "${exerciseEntry.caloriesBurned} calories"
            } else {
                "No calorie data"
            }
            
            // Distance (optional)
            tvDistance.text = if (exerciseEntry.distance != null) {
                "${String.format("%.1f", exerciseEntry.distance)} km"
            } else {
                ""
            }
            
            ratingMood.rating = exerciseEntry.mood.toFloat()
            tvNotes.text = exerciseEntry.notes.ifEmpty { "No notes" }
            
            // Set card color based on exercise type
            val cardColor = getExerciseTypeColor(exerciseEntry.exerciseType)
            exerciseCard.setCardBackgroundColor(ContextCompat.getColor(itemView.context, cardColor))
            
            // Set click listener
            exerciseCard.setOnClickListener {
                onExerciseEntryClick(exerciseEntry)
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

        private fun getExerciseTypeColor(type: com.sliit.habitapp.data.ExerciseType): Int {
            return when (type) {
                com.sliit.habitapp.data.ExerciseType.CARDIO -> R.color.exercise_cardio
                com.sliit.habitapp.data.ExerciseType.STRENGTH -> R.color.exercise_strength
                com.sliit.habitapp.data.ExerciseType.FLEXIBILITY -> R.color.exercise_flexibility
                com.sliit.habitapp.data.ExerciseType.BALANCE -> R.color.exercise_balance
                com.sliit.habitapp.data.ExerciseType.SPORTS -> R.color.wellness_primary
                com.sliit.habitapp.data.ExerciseType.YOGA -> R.color.wellness_secondary
                com.sliit.habitapp.data.ExerciseType.PILATES -> R.color.wellness_info
                com.sliit.habitapp.data.ExerciseType.DANCE -> R.color.wellness_accent
                com.sliit.habitapp.data.ExerciseType.WALKING -> R.color.wellness_success
                com.sliit.habitapp.data.ExerciseType.RUNNING -> R.color.wellness_warning
                com.sliit.habitapp.data.ExerciseType.CYCLING -> R.color.wellness_error
                com.sliit.habitapp.data.ExerciseType.SWIMMING -> R.color.hydration_optimal
                com.sliit.habitapp.data.ExerciseType.OTHER -> R.color.wellness_text_secondary
            }
        }
    }
}
