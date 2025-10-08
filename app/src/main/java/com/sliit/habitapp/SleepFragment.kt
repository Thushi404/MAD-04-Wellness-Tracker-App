package com.sliit.habitapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.sliit.habitapp.data.SleepEntry
import com.sliit.habitapp.data.WellnessDatabase
import java.text.SimpleDateFormat
import java.util.*

class SleepFragment : Fragment() {
    
    private lateinit var tvSleepGoal: TextView
    private lateinit var tvAvgSleep: TextView
    private lateinit var tvSleepStreak: TextView
    private lateinit var tvSleepScore: TextView
    private lateinit var barChart: BarChart
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddSleep: MaterialButton
    private lateinit var cardSleepGoal: MaterialCardView
    private lateinit var progressBarSleep: ProgressBar
    
    private lateinit var wellnessDatabase: WellnessDatabase
    private lateinit var sleepAdapter: SleepAdapter
    private val sleepEntries = mutableListOf<SleepEntry>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_sleep, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupDatabase()
        setupRecyclerView()
        setupChart()
        loadSleepData()
        updateSleepStats()
        
        btnAddSleep.setOnClickListener {
            showAddSleepDialog()
        }
        
        cardSleepGoal.setOnClickListener {
            showSleepGoalDialog()
        }
    }
    
    private fun initViews(view: View) {
        tvSleepGoal = view.findViewById(R.id.tvSleepGoal)
        tvAvgSleep = view.findViewById(R.id.tvAvgSleep)
        tvSleepStreak = view.findViewById(R.id.tvSleepStreak)
        tvSleepScore = view.findViewById(R.id.tvSleepScore)
        barChart = view.findViewById(R.id.barChart)
        recyclerView = view.findViewById(R.id.recyclerView)
        btnAddSleep = view.findViewById(R.id.btnAddSleep)
        cardSleepGoal = view.findViewById(R.id.cardSleepGoal)
        progressBarSleep = view.findViewById(R.id.progressBarSleep)
    }
    
    private fun setupDatabase() {
        wellnessDatabase = WellnessDatabase(requireContext())
    }
    
    private fun setupRecyclerView() {
        sleepAdapter = SleepAdapter(
            sleepEntries,
            onSleepEntryClick = { sleepEntry ->
                showEditSleepDialog(sleepEntry)
            },
            onSleepEntryDelete = { sleepEntry ->
                showDeleteConfirmationDialog(sleepEntry)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = sleepAdapter
    }
    
    private fun setupChart() {
        barChart.description.isEnabled = false
        barChart.setTouchEnabled(true)
        barChart.isDragEnabled = true
        barChart.setScaleEnabled(true)
        barChart.setPinchZoom(true)
        
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        
        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
    }
    
    private fun loadSleepData() {
        sleepEntries.clear()
        sleepEntries.addAll(wellnessDatabase.getSleepEntries().sortedByDescending { it.date })
        sleepAdapter.notifyDataSetChanged()
        updateChart()
    }
    
    private fun updateChart() {
        val last7Days = getLast7DaysSleepData()
        if (last7Days.isEmpty()) return
        
        val entries = mutableListOf<BarEntry>()
        last7Days.forEachIndexed { index, sleepHours ->
            entries.add(BarEntry(index.toFloat(), sleepHours.toFloat()))
        }
        
        val dataSet = BarDataSet(entries, "Sleep Hours").apply {
            color = requireContext().getColor(R.color.sleep_deep)
            setDrawValues(true)
            valueTextSize = 10f
        }
        
        val barData = BarData(dataSet)
        barChart.data = barData
        barChart.invalidate()
    }
    
    private fun getLast7DaysSleepData(): List<Double> {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<Double>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val sleepEntry = sleepEntries.find { it.date == dateStr }
            last7Days.add(sleepEntry?.totalSleepHours ?: 0.0)
        }
        
        return last7Days
    }
    
    private fun updateSleepStats() {
        val settings = wellnessDatabase.getSettings()
        val goalHours = settings.dailyGoalSleep
        
        tvSleepGoal.text = "${String.format("%.1f", goalHours)} hours"
        
        if (sleepEntries.isNotEmpty()) {
            val avgSleep = sleepEntries.map { it.totalSleepHours }.average()
            tvAvgSleep.text = "${String.format("%.1f", avgSleep)} hours"
            
            val sleepScore = calculateSleepScore(avgSleep, goalHours)
            tvSleepScore.text = "$sleepScore/100"
            
            // Update progress bar
            val progress = ((avgSleep / goalHours) * 100).toInt().coerceIn(0, 100)
            progressBarSleep.progress = progress
            
            // Calculate sleep streak
            val streak = calculateSleepStreak()
            tvSleepStreak.text = "$streak days"
        } else {
            tvAvgSleep.text = "No data"
            tvSleepScore.text = "0/100"
            tvSleepStreak.text = "0 days"
            progressBarSleep.progress = 0
        }
    }
    
    private fun calculateSleepScore(avgSleep: Double, goalSleep: Double): Int {
        val ratio = avgSleep / goalSleep
        return when {
            ratio >= 1.0 -> 100
            ratio >= 0.9 -> 90
            ratio >= 0.8 -> 80
            ratio >= 0.7 -> 70
            ratio >= 0.6 -> 60
            else -> (ratio * 60).toInt()
        }
    }
    
    private fun calculateSleepStreak(): Int {
        var streak = 0
        val calendar = Calendar.getInstance()
        
        for (i in 0 until sleepEntries.size) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val sleepEntry = sleepEntries.find { it.date == dateStr }
            if (sleepEntry != null && sleepEntry.totalSleepHours >= 7.0) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }
    
    private fun showAddSleepDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_sleep_entry_simple, null)
        
        val etBedtime = dialogView.findViewById<EditText>(R.id.etBedtime)
        val etWakeTime = dialogView.findViewById<EditText>(R.id.etWakeTime)
        val etSleepQuality = dialogView.findViewById<RatingBar>(R.id.etSleepQuality)
        val etNotes = dialogView.findViewById<EditText>(R.id.etNotes)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Sleep Entry")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val bedtime = etBedtime.text.toString().trim()
                val wakeTime = etWakeTime.text.toString().trim()
                val notes = etNotes.text.toString().trim()
                
                if (bedtime.isNotEmpty() && wakeTime.isNotEmpty()) {
                    val sleepHours = calculateSleepHours(bedtime, wakeTime)
                    val sleepEntry = SleepEntry(
                        bedtime = bedtime,
                        wakeTime = wakeTime,
                        totalSleepHours = sleepHours,
                        sleepQuality = etSleepQuality.rating.toInt(),
                        notes = notes
                    )
                    
                    wellnessDatabase.saveSleepEntry(sleepEntry)
                    loadSleepData()
                    updateSleepStats()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showEditSleepDialog(sleepEntry: SleepEntry) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_sleep_entry_simple, null)
        
        val etBedtime = dialogView.findViewById<EditText>(R.id.etBedtime)
        val etWakeTime = dialogView.findViewById<EditText>(R.id.etWakeTime)
        val etSleepQuality = dialogView.findViewById<RatingBar>(R.id.etSleepQuality)
        val etNotes = dialogView.findViewById<EditText>(R.id.etNotes)
        
        // Populate fields
        etBedtime.setText(sleepEntry.bedtime)
        etWakeTime.setText(sleepEntry.wakeTime)
        etSleepQuality.rating = sleepEntry.sleepQuality.toFloat()
        etNotes.setText(sleepEntry.notes)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Sleep Entry")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val bedtime = etBedtime.text.toString().trim()
                val wakeTime = etWakeTime.text.toString().trim()
                val notes = etNotes.text.toString().trim()
                
                if (bedtime.isNotEmpty() && wakeTime.isNotEmpty()) {
                    val sleepHours = calculateSleepHours(bedtime, wakeTime)
                    val updatedEntry = sleepEntry.copy(
                        bedtime = bedtime,
                        wakeTime = wakeTime,
                        totalSleepHours = sleepHours,
                        sleepQuality = etSleepQuality.rating.toInt(),
                        notes = notes
                    )
                    
                    wellnessDatabase.saveSleepEntry(updatedEntry)
                    loadSleepData()
                    updateSleepStats()
                }
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Delete") { _, _ ->
                showDeleteConfirmation(sleepEntry)
            }
            .show()
    }
    
    private fun showDeleteConfirmation(sleepEntry: SleepEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Sleep Entry")
            .setMessage("Are you sure you want to delete this sleep entry?")
            .setPositiveButton("Delete") { _, _ ->
                wellnessDatabase.deleteSleepEntry(sleepEntry.id)
                loadSleepData()
                updateSleepStats()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDeleteConfirmationDialog(sleepEntry: SleepEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Sleep Entry")
            .setMessage("Are you sure you want to delete this sleep entry for ${formatDate(sleepEntry.date)}?")
            .setPositiveButton("Delete") { _, _ ->
                // Debug logging
                android.util.Log.d("SleepFragment", "Deleting sleep entry: ${sleepEntry.id}")
                wellnessDatabase.deleteSleepEntry(sleepEntry.id)
                loadSleepData()
                updateSleepStats()
                android.util.Log.d("SleepFragment", "Sleep entry deleted successfully")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showSleepGoalDialog() {
        val settings = wellnessDatabase.getSettings()
        val input = EditText(requireContext()).apply {
            setText(settings.dailyGoalSleep.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Sleep Goal")
            .setMessage("How many hours of sleep do you want to aim for per night?")
            .setView(input)
            .setPositiveButton("Set") { _, _ ->
                val goalHours = input.text.toString().toDoubleOrNull() ?: 8.0
                val updatedSettings = settings.copy(dailyGoalSleep = goalHours)
                wellnessDatabase.saveSettings(updatedSettings)
                updateSleepStats()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun calculateSleepHours(bedtime: String, wakeTime: String): Double {
        try {
            val bedtimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val bedtimeDate = bedtimeFormat.parse(bedtime)
            val wakeTimeDate = bedtimeFormat.parse(wakeTime)
            
            if (bedtimeDate != null && wakeTimeDate != null) {
                var diff = wakeTimeDate.time - bedtimeDate.time
                if (diff < 0) {
                    diff += 24 * 60 * 60 * 1000 // Add 24 hours
                }
                return diff / (60 * 60 * 1000.0) // Convert to hours
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0.0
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
}
