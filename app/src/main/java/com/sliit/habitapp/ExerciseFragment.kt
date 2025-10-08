package com.sliit.habitapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.sliit.habitapp.data.*
import java.text.SimpleDateFormat
import java.util.*

class ExerciseFragment : Fragment() {
    
    private lateinit var tvExerciseGoal: TextView
    private lateinit var tvTotalMinutes: TextView
    private lateinit var tvTotalCalories: TextView
    private lateinit var tvExerciseStreak: TextView
    private lateinit var pieChart: PieChart
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddExercise: MaterialButton
    private lateinit var cardExerciseGoal: MaterialCardView
    private lateinit var progressBarExercise: ProgressBar
    
    private lateinit var wellnessDatabase: WellnessDatabase
    private lateinit var exerciseAdapter: ExerciseAdapter
    private val exerciseEntries = mutableListOf<ExerciseEntry>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exercise, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupDatabase()
        setupRecyclerView()
        setupChart()
        loadExerciseData()
        updateExerciseStats()
        
        btnAddExercise.setOnClickListener {
            showAddExerciseDialog()
        }
        
        cardExerciseGoal.setOnClickListener {
            showExerciseGoalDialog()
        }
    }
    
    private fun initViews(view: View) {
        tvExerciseGoal = view.findViewById(R.id.tvExerciseGoal)
        tvTotalMinutes = view.findViewById(R.id.tvTotalMinutes)
        tvTotalCalories = view.findViewById(R.id.tvTotalCalories)
        tvExerciseStreak = view.findViewById(R.id.tvExerciseStreak)
        pieChart = view.findViewById(R.id.pieChart)
        recyclerView = view.findViewById(R.id.recyclerView)
        btnAddExercise = view.findViewById(R.id.btnAddExercise)
        cardExerciseGoal = view.findViewById(R.id.cardExerciseGoal)
        progressBarExercise = view.findViewById(R.id.progressBarExercise)
    }
    
    private fun setupDatabase() {
        wellnessDatabase = WellnessDatabase(requireContext())
    }
    
    private fun setupRecyclerView() {
        exerciseAdapter = ExerciseAdapter(exerciseEntries) { exerciseEntry ->
            showEditExerciseDialog(exerciseEntry)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = exerciseAdapter
    }
    
    private fun setupChart() {
        pieChart.description.isEnabled = false
        pieChart.setTouchEnabled(true)
        pieChart.setHoleColor(requireContext().getColor(R.color.wellness_surface))
        pieChart.setTransparentCircleAlpha(0)
    }
    
    private fun loadExerciseData() {
        exerciseEntries.clear()
        exerciseEntries.addAll(wellnessDatabase.getExerciseEntries().sortedByDescending { it.date })
        exerciseAdapter.notifyDataSetChanged()
        updateChart()
    }
    
    private fun updateChart() {
        val exerciseTypes = exerciseEntries.groupBy { it.exerciseType }
            .mapValues { (_, entries) -> entries.sumOf { it.duration } }
        
        if (exerciseTypes.isEmpty()) return
        
        val entries = mutableListOf<PieEntry>()
        val colors = mutableListOf<Int>()
        
        exerciseTypes.forEach { (type, minutes) ->
            entries.add(PieEntry(minutes.toFloat(), type.displayName))
            colors.add(getExerciseTypeColor(type))
        }
        
        val dataSet = PieDataSet(entries, "Exercise Types").apply {
            this.colors = colors
            valueTextSize = 12f
            setDrawValues(true)
        }
        
        val pieData = PieData(dataSet)
        pieChart.data = pieData
        pieChart.invalidate()
    }
    
    private fun getExerciseTypeColor(type: ExerciseType): Int {
        return when (type) {
            ExerciseType.CARDIO -> requireContext().getColor(R.color.exercise_cardio)
            ExerciseType.STRENGTH -> requireContext().getColor(R.color.exercise_strength)
            ExerciseType.FLEXIBILITY -> requireContext().getColor(R.color.exercise_flexibility)
            ExerciseType.BALANCE -> requireContext().getColor(R.color.exercise_balance)
            ExerciseType.SPORTS -> requireContext().getColor(R.color.wellness_primary)
            ExerciseType.YOGA -> requireContext().getColor(R.color.wellness_secondary)
            ExerciseType.PILATES -> requireContext().getColor(R.color.wellness_info)
            ExerciseType.DANCE -> requireContext().getColor(R.color.wellness_accent)
            ExerciseType.WALKING -> requireContext().getColor(R.color.wellness_success)
            ExerciseType.RUNNING -> requireContext().getColor(R.color.wellness_warning)
            ExerciseType.CYCLING -> requireContext().getColor(R.color.wellness_error)
            ExerciseType.SWIMMING -> requireContext().getColor(R.color.hydration_optimal)
            ExerciseType.OTHER -> requireContext().getColor(R.color.wellness_text_secondary)
        }
    }
    
    private fun updateExerciseStats() {
        val settings = wellnessDatabase.getSettings()
        val weeklyGoal = settings.weeklyGoalExercise
        
        tvExerciseGoal.text = "$weeklyGoal min/week"
        
        if (exerciseEntries.isNotEmpty()) {
            val totalMinutes = exerciseEntries.sumOf { it.duration }
            val totalCalories = exerciseEntries.sumOf { it.caloriesBurned ?: 0 }
            
            tvTotalMinutes.text = "$totalMinutes minutes"
            tvTotalCalories.text = "$totalCalories calories"
            
            // Update progress bar (weekly goal)
            val weeklyMinutes = getWeeklyExerciseMinutes()
            val progress = ((weeklyMinutes.toDouble() / weeklyGoal) * 100).toInt().coerceIn(0, 100)
            progressBarExercise.progress = progress
            
            // Calculate exercise streak
            val streak = calculateExerciseStreak()
            tvExerciseStreak.text = "$streak days"
        } else {
            tvTotalMinutes.text = "0 minutes"
            tvTotalCalories.text = "0 calories"
            tvExerciseStreak.text = "0 days"
            progressBarExercise.progress = 0
        }
    }
    
    private fun getWeeklyExerciseMinutes(): Int {
        val calendar = Calendar.getInstance()
        val weekStart = calendar.apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val weekStartStr = dateFormat.format(weekStart)
        
        return exerciseEntries
            .filter { it.date >= weekStartStr }
            .sumOf { it.duration }
    }
    
    private fun calculateExerciseStreak(): Int {
        var streak = 0
        val calendar = Calendar.getInstance()
        
        for (i in 0 until 30) { // Check last 30 days
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayExercises = exerciseEntries.filter { it.date == dateStr }
            if (dayExercises.isNotEmpty() && dayExercises.sumOf { it.duration } >= 30) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }
    
    private fun showAddExerciseDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_exercise_entry_simple, null)
        
        val spinnerType = dialogView.findViewById<Spinner>(R.id.spinnerType)
        val etDuration = dialogView.findViewById<EditText>(R.id.etDuration)
        val spinnerIntensity = dialogView.findViewById<Spinner>(R.id.spinnerIntensity)
        val etCalories = dialogView.findViewById<EditText>(R.id.etCalories)
        val etDistance = dialogView.findViewById<EditText>(R.id.etDistance)
        val ratingMood = dialogView.findViewById<RatingBar>(R.id.ratingMood)
        val etNotes = dialogView.findViewById<EditText>(R.id.etNotes)
        
        // Setup spinners
        val exerciseTypes = ExerciseType.values()
        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, exerciseTypes.map { it.displayName })
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerType.adapter = typeAdapter
        
        val intensities = ExerciseIntensity.values()
        val intensityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intensities.map { it.displayName })
        intensityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerIntensity.adapter = intensityAdapter
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Exercise Entry")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val duration = etDuration.text.toString().trim().toIntOrNull() ?: 0
                val calories = etCalories.text.toString().trim().toIntOrNull()
                val distance = etDistance.text.toString().trim().toDoubleOrNull()
                val notes = etNotes.text.toString().trim()
                
                if (duration > 0) {
                    val exerciseEntry = ExerciseEntry(
                        exerciseType = exerciseTypes[spinnerType.selectedItemPosition],
                        duration = duration,
                        intensity = intensities[spinnerIntensity.selectedItemPosition],
                        caloriesBurned = calories,
                        distance = distance,
                        mood = ratingMood.rating.toInt(),
                        notes = notes
                    )
                    
                    wellnessDatabase.saveExerciseEntry(exerciseEntry)
                    loadExerciseData()
                    updateExerciseStats()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showEditExerciseDialog(exerciseEntry: ExerciseEntry) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_exercise_entry_simple, null)
        
        val spinnerType = dialogView.findViewById<Spinner>(R.id.spinnerType)
        val etDuration = dialogView.findViewById<EditText>(R.id.etDuration)
        val spinnerIntensity = dialogView.findViewById<Spinner>(R.id.spinnerIntensity)
        val etCalories = dialogView.findViewById<EditText>(R.id.etCalories)
        val etDistance = dialogView.findViewById<EditText>(R.id.etDistance)
        val ratingMood = dialogView.findViewById<RatingBar>(R.id.ratingMood)
        val etNotes = dialogView.findViewById<EditText>(R.id.etNotes)
        
        // Setup spinners
        val exerciseTypes = ExerciseType.values()
        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, exerciseTypes.map { it.displayName })
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerType.adapter = typeAdapter
        
        val intensities = ExerciseIntensity.values()
        val intensityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intensities.map { it.displayName })
        intensityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerIntensity.adapter = intensityAdapter
        
        // Populate fields
        spinnerType.setSelection(exerciseTypes.indexOf(exerciseEntry.exerciseType))
        etDuration.setText(exerciseEntry.duration.toString())
        spinnerIntensity.setSelection(intensities.indexOf(exerciseEntry.intensity))
        etCalories.setText(exerciseEntry.caloriesBurned?.toString() ?: "")
        etDistance.setText(exerciseEntry.distance?.toString() ?: "")
        ratingMood.rating = exerciseEntry.mood.toFloat()
        etNotes.setText(exerciseEntry.notes)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Exercise Entry")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val duration = etDuration.text.toString().trim().toIntOrNull() ?: 0
                val calories = etCalories.text.toString().trim().toIntOrNull()
                val distance = etDistance.text.toString().trim().toDoubleOrNull()
                val notes = etNotes.text.toString().trim()
                
                if (duration > 0) {
                    val updatedEntry = exerciseEntry.copy(
                        exerciseType = exerciseTypes[spinnerType.selectedItemPosition],
                        duration = duration,
                        intensity = intensities[spinnerIntensity.selectedItemPosition],
                        caloriesBurned = calories,
                        distance = distance,
                        mood = ratingMood.rating.toInt(),
                        notes = notes
                    )
                    
                    wellnessDatabase.saveExerciseEntry(updatedEntry)
                    loadExerciseData()
                    updateExerciseStats()
                }
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Delete") { _, _ ->
                showDeleteConfirmation(exerciseEntry)
            }
            .show()
    }
    
    private fun showDeleteConfirmation(exerciseEntry: ExerciseEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Exercise Entry")
            .setMessage("Are you sure you want to delete this exercise entry?")
            .setPositiveButton("Delete") { _, _ ->
                wellnessDatabase.deleteExerciseEntry(exerciseEntry.id)
                loadExerciseData()
                updateExerciseStats()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showExerciseGoalDialog() {
        val settings = wellnessDatabase.getSettings()
        val input = EditText(requireContext()).apply {
            setText(settings.weeklyGoalExercise.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Weekly Exercise Goal")
            .setMessage("How many minutes of exercise do you want to aim for per week?")
            .setView(input)
            .setPositiveButton("Set") { _, _ ->
                val weeklyGoal = input.text.toString().toIntOrNull() ?: 150
                val updatedSettings = settings.copy(weeklyGoalExercise = weeklyGoal)
                wellnessDatabase.saveSettings(updatedSettings)
                updateExerciseStats()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
