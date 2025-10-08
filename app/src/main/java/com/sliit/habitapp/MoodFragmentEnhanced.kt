package com.sliit.habitapp

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodFragmentEnhanced : Fragment() {

    private lateinit var emojiContainer: LinearLayout
    private lateinit var btnAddEntry: MaterialButton
    private lateinit var btnShareSummary: MaterialButton
    private lateinit var btnMoodHistory: MaterialButton
    private lateinit var btnMoodInsights: ImageView
    private lateinit var recyclerView: RecyclerView
    private lateinit var lineChart: LineChart
    private lateinit var etMoodNotes: TextInputEditText
    private lateinit var tilMoodNotes: TextInputLayout
    private lateinit var tvMoodDescription: TextView
    private lateinit var tvAverageMood: TextView
    private lateinit var tvMoodStreak: TextView
    private lateinit var tvBestMood: TextView
    private lateinit var tvGoalProgress: TextView
    private lateinit var progressMoodGoal: ProgressBar
    private lateinit var tvMoodTrend: TextView
    private lateinit var tvMoodInsight: TextView
    
    private lateinit var moodAdapter: MoodAdapter
    private val moodEntries = mutableListOf<MoodEntry>()
    private val gson = Gson()
    private var selectedEmoji: String = "😐"
    private var selectedMoodValue: Int = 3

    // Enhanced mood data with descriptions
    private val moodData = mapOf(
        "😃" to MoodData(5, "Excellent", "You're feeling amazing! Keep up the positive energy!"),
        "🙂" to MoodData(4, "Good", "You're in a good mood today. That's wonderful!"),
        "😐" to MoodData(3, "Neutral", "You're feeling okay. Maybe try something that makes you happy?"),
        "😔" to MoodData(2, "Down", "You're feeling a bit low. Remember, it's okay to not be okay."),
        "😡" to MoodData(1, "Frustrated", "You're feeling frustrated. Take some deep breaths and be kind to yourself.")
    )

    data class MoodData(val value: Int, val label: String, val description: String)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_enhanced, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupEnhancedEmojiSelector()
        setupRecyclerView()
        setupChart()
        loadMoodEntries()
        updateMoodStats()
        updateMoodInsights()
        
        btnAddEntry.setOnClickListener {
            addMoodEntry()
        }
        
        btnShareSummary.setOnClickListener {
            shareWeeklySummary()
        }
        
        btnMoodHistory.setOnClickListener {
            showMoodHistoryDialog()
        }
        
        btnMoodInsights.setOnClickListener {
            showDetailedInsights()
        }
    }

    private fun initViews(view: View) {
        emojiContainer = view.findViewById(R.id.emojiContainer)
        btnAddEntry = view.findViewById(R.id.btnAddEntry)
        btnShareSummary = view.findViewById(R.id.btnShareSummary)
        btnMoodHistory = view.findViewById(R.id.btnMoodHistory)
        btnMoodInsights = view.findViewById(R.id.btnMoodInsights)
        recyclerView = view.findViewById(R.id.recyclerView)
        lineChart = view.findViewById(R.id.lineChart)
        etMoodNotes = view.findViewById(R.id.etMoodNotes)
        tilMoodNotes = view.findViewById(R.id.tilMoodNotes)
        tvMoodDescription = view.findViewById(R.id.tvMoodDescription)
        tvAverageMood = view.findViewById(R.id.tvAverageMood)
        tvMoodStreak = view.findViewById(R.id.tvMoodStreak)
        tvBestMood = view.findViewById(R.id.tvBestMood)
        tvGoalProgress = view.findViewById(R.id.tvGoalProgress)
        progressMoodGoal = view.findViewById(R.id.progressMoodGoal)
        tvMoodTrend = view.findViewById(R.id.tvMoodTrend)
        tvMoodInsight = view.findViewById(R.id.tvMoodInsight)
    }

    private fun setupEnhancedEmojiSelector() {
        val emojis = listOf("😃", "🙂", "😐", "😔", "😡")
        
        emojis.forEach { emoji ->
            val cardView = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 12
                }
                radius = 16f
                elevation = 4f
                setCardBackgroundColor(requireContext().getColor(R.color.wellness_surface))
                setOnClickListener {
                    selectEmoji(emoji)
                }
            }
            
            val textView = TextView(requireContext()).apply {
                text = emoji
                textSize = 32f
                gravity = android.view.Gravity.CENTER
                setPadding(16, 16, 16, 16)
            }
            
            cardView.addView(textView)
            emojiContainer.addView(cardView)
        }
        
        updateEmojiSelection()
    }

    private fun selectEmoji(emoji: String) {
        selectedEmoji = emoji
        selectedMoodValue = moodData[emoji]?.value ?: 3
        
        // Animate selection
        animateEmojiSelection()
        updateMoodDescription()
    }

    private fun animateEmojiSelection() {
        for (i in 0 until emojiContainer.childCount) {
            val cardView = emojiContainer.getChildAt(i) as MaterialCardView
            val textView = cardView.getChildAt(0) as TextView
            
            if (textView.text.toString() == selectedEmoji) {
                // Animate selected emoji
                val scaleAnimator = ObjectAnimator.ofFloat(cardView, "scaleX", 1f, 1.2f, 1f)
                val scaleYAnimator = ObjectAnimator.ofFloat(cardView, "scaleY", 1f, 1.2f, 1f)
                scaleAnimator.duration = 300
                scaleYAnimator.duration = 300
                scaleAnimator.interpolator = AccelerateDecelerateInterpolator()
                scaleYAnimator.interpolator = AccelerateDecelerateInterpolator()
                scaleAnimator.start()
                scaleYAnimator.start()
                
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_primary_light))
            } else {
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_surface))
            }
        }
    }

    private fun updateEmojiSelection() {
        for (i in 0 until emojiContainer.childCount) {
            val cardView = emojiContainer.getChildAt(i) as MaterialCardView
            val textView = cardView.getChildAt(0) as TextView
            
            if (textView.text.toString() == selectedEmoji) {
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_primary_light))
            } else {
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_surface))
            }
        }
    }

    private fun updateMoodDescription() {
        val moodInfo = moodData[selectedEmoji]
        tvMoodDescription.text = moodInfo?.description ?: "Select your mood above"
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moodEntries)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = moodAdapter
    }

    private fun setupChart() {
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)
        lineChart.setBackgroundColor(requireContext().getColor(R.color.wellness_surface))
        
        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.textColor = requireContext().getColor(R.color.wellness_text_secondary)
        xAxis.textSize = 10f
        
        lineChart.axisLeft.setDrawGridLines(false)
        lineChart.axisLeft.textColor = requireContext().getColor(R.color.wellness_text_secondary)
        lineChart.axisLeft.textSize = 10f
        lineChart.axisRight.isEnabled = false
        lineChart.legend.isEnabled = false
    }

    private fun loadMoodEntries() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("moodEntries", null)
        
        if (json != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            val savedEntries: MutableList<MoodEntry> = gson.fromJson(json, type)
            moodEntries.clear()
            moodEntries.addAll(savedEntries.sortedByDescending { it.timestamp })
        }
        
        moodAdapter.notifyDataSetChanged()
        updateChart()
    }

    private fun addMoodEntry() {
        val notes = etMoodNotes.text.toString().trim()
        val newEntry = MoodEntry(
            emoji = selectedEmoji
        )
        
        moodEntries.add(0, newEntry)
        moodAdapter.notifyItemInserted(0)
        saveMoodEntries()
        updateChart()
        updateMoodStats()
        updateMoodInsights()
        
        // Clear notes field
        etMoodNotes.text?.clear()
        
        // Show success animation
        showSuccessAnimation()
    }

    private fun showSuccessAnimation() {
        val animator = ObjectAnimator.ofFloat(btnAddEntry, "scaleX", 1f, 1.1f, 1f)
        val animatorY = ObjectAnimator.ofFloat(btnAddEntry, "scaleY", 1f, 1.1f, 1f)
        animator.duration = 200
        animatorY.duration = 200
        animator.start()
        animatorY.start()
        
        Toast.makeText(requireContext(), "Mood recorded! 🎉", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodEntries() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = gson.toJson(moodEntries)
        sharedPrefs.edit().putString("moodEntries", json).apply()
    }

    private fun updateChart() {
        val last7Days = getLast7DaysMoodData()
        if (last7Days.isEmpty()) return
        
        val entries = mutableListOf<Entry>()
        last7Days.forEachIndexed { index, moodValue ->
            entries.add(Entry(index.toFloat(), moodValue.toFloat()))
        }
        
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = requireContext().getColor(R.color.wellness_primary)
            setCircleColor(requireContext().getColor(R.color.wellness_primary))
            lineWidth = 3f
            circleRadius = 6f
            setDrawFilled(true)
            fillColor = requireContext().getColor(R.color.wellness_primary)
            fillAlpha = 30
            setDrawValues(false)
        }
        
        val lineData = LineData(dataSet)
        lineChart.data = lineData
        lineChart.invalidate()
    }

    private fun getLast7DaysMoodData(): List<Float> {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<Float>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayMoods = moodEntries.filter { it.date == dateStr }
            val avgMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { it.moodValue.toFloat() }.average().toFloat()
            } else {
                3f // Neutral if no data
            }
            last7Days.add(avgMood)
        }
        
        return last7Days
    }

    private fun updateMoodStats() {
        if (moodEntries.isEmpty()) {
            tvAverageMood.text = "0.0"
            tvMoodStreak.text = "0"
            tvBestMood.text = "0.0"
            tvGoalProgress.text = "0/5 days"
            progressMoodGoal.progress = 0
            return
        }

        // Calculate average mood
        val avgMood = moodEntries.map { it.moodValue }.average()
        tvAverageMood.text = String.format("%.1f", avgMood)

        // Calculate streak
        val streak = calculateMoodStreak()
        tvMoodStreak.text = streak.toString()

        // Calculate best mood
        val bestMood = moodEntries.maxOfOrNull { it.moodValue } ?: 0
        tvBestMood.text = bestMood.toString()

        // Calculate goal progress
        val positiveDays = getPositiveDaysThisWeek()
        val goalProgress = (positiveDays * 100) / 5
        tvGoalProgress.text = "$positiveDays/5 days"
        progressMoodGoal.progress = goalProgress
    }

    private fun calculateMoodStreak(): Int {
        var streak = 0
        val calendar = Calendar.getInstance()
        
        for (i in 0 until 30) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayMoods = moodEntries.filter { it.date == dateStr }
            if (dayMoods.isNotEmpty()) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }

    private fun getPositiveDaysThisWeek(): Int {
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
        
        val weekMoods = moodEntries.filter { it.date >= weekStartStr }
        val positiveDays = weekMoods.groupBy { it.date }
            .count { (_, moods) -> moods.any { it.moodValue >= 4 } }
        
        return positiveDays
    }

    private fun updateMoodInsights() {
        val last7Days = getLast7DaysMoodData()
        if (last7Days.isEmpty()) {
            tvMoodTrend.text = "No data"
            tvMoodInsight.text = "Start tracking your mood to see insights!"
            return
        }

        // Calculate trend
        val firstHalf = last7Days.take(3).average()
        val secondHalf = last7Days.takeLast(3).average()
        
        val trend = when {
            secondHalf > firstHalf + 0.5 -> "↗ Improving"
            secondHalf < firstHalf - 0.5 -> "↘ Declining"
            else -> "→ Stable"
        }
        
        tvMoodTrend.text = trend
        tvMoodTrend.setTextColor(when {
            secondHalf > firstHalf + 0.5 -> requireContext().getColor(R.color.wellness_success)
            secondHalf < firstHalf - 0.5 -> requireContext().getColor(R.color.wellness_error)
            else -> requireContext().getColor(R.color.wellness_text_secondary)
        })

        // Generate insight
        val avgMood = last7Days.average()
        val insight = when {
            avgMood >= 4.5 -> "You're in an amazing mood! Your positivity is inspiring! 🌟"
            avgMood >= 3.5 -> "You're feeling great! Keep up the positive energy! 😊"
            avgMood >= 2.5 -> "You're doing okay. Remember to take care of yourself! 💙"
            else -> "It's okay to have tough days. You're stronger than you think! 💪"
        }
        
        tvMoodInsight.text = insight
    }

    private fun shareWeeklySummary() {
        val last7Days = getLast7DaysMoodData()
        val avgMood = if (last7Days.isNotEmpty()) {
            last7Days.average()
        } else 3.0
        
        val moodText = when {
            avgMood >= 4 -> "Excellent"
            avgMood >= 3 -> "Good"
            avgMood >= 2 -> "Okay"
            else -> "Challenging"
        }
        
        val streak = calculateMoodStreak()
        val positiveDays = getPositiveDaysThisWeek()
        
        val summary = """
            📊 My Weekly Mood Summary:
            
            Average Mood: $moodText (${String.format("%.1f", avgMood)}/5)
            Tracking Streak: $streak days
            Positive Days: $positiveDays/5
            
            Tracked with Wellness Tracker app! 💚
        """.trimIndent()
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, summary)
            type = "text/plain"
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share Weekly Summary"))
    }

    private fun showMoodHistoryDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_mood_history, null)
        
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerViewHistory)
        val adapter = MoodAdapter(moodEntries)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Mood History")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun showDetailedInsights() {
        val insights = generateDetailedInsights()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detailed Mood Insights")
            .setMessage(insights)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun generateDetailedInsights(): String {
        val last7Days = getLast7DaysMoodData()
        if (last7Days.isEmpty()) return "No mood data available yet."
        
        val avgMood = last7Days.average()
        val bestDay = last7Days.maxOrNull() ?: 0f
        val worstDay = last7Days.minOrNull() ?: 0f
        val streak = calculateMoodStreak()
        val positiveDays = getPositiveDaysThisWeek()
        
        return """
            📈 Your Mood Analytics:
            
            • Average Mood: ${String.format("%.1f", avgMood)}/5
            • Best Day: ${String.format("%.1f", bestDay)}/5
            • Most Challenging Day: ${String.format("%.1f", worstDay)}/5
            • Tracking Streak: $streak days
            • Positive Days This Week: $positiveDays/5
            
            💡 Tips:
            ${if (avgMood < 3) "• Try to engage in activities that bring you joy\n• Consider talking to someone about your feelings" else "• You're doing great! Keep up the positive habits"}
        """.trimIndent()
    }
}
