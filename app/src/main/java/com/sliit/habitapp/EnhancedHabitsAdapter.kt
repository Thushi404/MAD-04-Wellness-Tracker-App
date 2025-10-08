package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.sliit.habitapp.data.Habit as WellnessHabit
import com.sliit.habitapp.data.HabitCategory
import com.sliit.habitapp.data.HabitPriority

class EnhancedHabitsAdapter(
    private val habits: MutableList<WellnessHabit>,
    private val onHabitChecked: (WellnessHabit, Boolean) -> Unit,
    private val onHabitEdit: (WellnessHabit) -> Unit,
    private val onHabitDelete: (WellnessHabit) -> Unit,
    private val onHabitView: (WellnessHabit) -> Unit
) : RecyclerView.Adapter<EnhancedHabitsAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit_enhanced, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabit(updatedHabit: WellnessHabit) {
        val index = habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            notifyItemChanged(index)
        }
    }

    fun removeHabit(habit: WellnessHabit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun addHabit(habit: WellnessHabit) {
        habits.add(habit)
        notifyItemInserted(habits.size - 1)
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val habitCard: MaterialCardView = itemView.findViewById(R.id.habitCard)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvTarget: TextView = itemView.findViewById(R.id.tvTarget)
        private val tvStreak: TextView = itemView.findViewById(R.id.tvStreak)
        private val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        private val chipCategory: Chip = itemView.findViewById(R.id.chipCategory)
        private val chipPriority: Chip = itemView.findViewById(R.id.chipPriority)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
        private val btnView: ImageButton = itemView.findViewById(R.id.btnView)

        fun bind(habit: WellnessHabit) {
            // Safe null handling for all fields
            tvTitle.text = habit.title ?: "Untitled Habit"
            tvDescription.text = habit.description?.ifEmpty { "No description" } ?: "No description"
            tvTarget.text = "${habit.targetValue} ${habit.unit ?: "times"}"
            tvStreak.text = "🔥 ${habit.streakCount} days"
            
            // Category chip
            chipCategory.text = habit.category?.displayName ?: "General"
            chipCategory.setChipBackgroundColorResource(getCategoryColor(habit.category ?: HabitCategory.HEALTH))
            
            // Priority chip
            chipPriority.text = habit.priority?.displayName ?: "Medium"
            chipPriority.setChipBackgroundColorResource(getPriorityColor(habit.priority ?: HabitPriority.MEDIUM))
            
            // Progress bar (for daily habits, show completion status)
            if (habit.frequency == com.sliit.habitapp.data.HabitFrequency.DAILY) {
                progressBar.max = habit.targetValue
                progressBar.progress = if (habit.isActive) 0 else habit.targetValue
                progressBar.visibility = View.VISIBLE
            } else {
                progressBar.visibility = View.GONE
            }

            // Card styling based on completion and priority
            val cardColor = when {
                !habit.isActive -> ContextCompat.getColor(itemView.context, R.color.wellness_surface_dim)
                (habit.priority ?: HabitPriority.MEDIUM) == HabitPriority.CRITICAL -> ContextCompat.getColor(itemView.context, R.color.wellness_error_light)
                (habit.priority ?: HabitPriority.MEDIUM) == HabitPriority.HIGH -> ContextCompat.getColor(itemView.context, R.color.wellness_warning_light)
                else -> ContextCompat.getColor(itemView.context, R.color.wellness_surface)
            }
            habitCard.setCardBackgroundColor(cardColor)

            // Set up click listeners
            cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                onHabitChecked(habit, isChecked)
            }

            btnEdit.setOnClickListener {
                onHabitEdit(habit)
            }

            btnDelete.setOnClickListener {
                onHabitDelete(habit)
            }

            btnView.setOnClickListener {
                onHabitView(habit)
            }

            // Make entire card clickable for viewing details
            habitCard.setOnClickListener {
                onHabitView(habit)
            }
        }

        private fun getCategoryColor(category: HabitCategory): Int {
            return when (category) {
                HabitCategory.HEALTH -> R.color.habit_health
                HabitCategory.FITNESS -> R.color.habit_fitness
                HabitCategory.MENTAL -> R.color.habit_mental
                HabitCategory.SOCIAL -> R.color.habit_social
                HabitCategory.LEARNING -> R.color.habit_learning
                HabitCategory.PRODUCTIVITY -> R.color.habit_productivity
                HabitCategory.CREATIVE -> R.color.habit_creative
                HabitCategory.SPIRITUAL -> R.color.habit_spiritual
                HabitCategory.PERSONAL -> R.color.wellness_primary
            }
        }

        private fun getPriorityColor(priority: HabitPriority): Int {
            return when (priority) {
                HabitPriority.LOW -> R.color.wellness_success
                HabitPriority.MEDIUM -> R.color.wellness_warning
                HabitPriority.HIGH -> R.color.wellness_error
                HabitPriority.CRITICAL -> R.color.wellness_error
            }
        }
    }
}
