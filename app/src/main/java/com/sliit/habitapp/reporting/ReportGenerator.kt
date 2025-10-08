package com.sliit.habitapp.reporting

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import com.sliit.habitapp.data.*
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class ReportGenerator(private val context: Context) {
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    
    fun generateWeeklyReport(
        weekStart: String,
        weekEnd: String,
        data: WellnessDataExport
    ): File {
        val reportData = generateReportData(weekStart, weekEnd, data)
        return createPDFReport(reportData)
    }
    
    fun generateMonthlyReport(
        month: String,
        data: WellnessDataExport
    ): File {
        val reportData = generateMonthlyReportData(month, data)
        return createPDFReport(reportData)
    }
    
    fun exportToCSV(data: WellnessDataExport): File {
        val fileName = "wellness_data_${dateFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        
        FileWriter(file).use { writer ->
            // Write CSV header
            writer.append("Type,Date,Title,Value,Unit,Notes\n")
            
            // Export habits
            data.habits.forEach { habit ->
                writer.append("Habit,${habit.createdAt},${habit.title},${habit.targetValue},${habit.unit},${habit.description}\n")
            }
            
            // Export habit entries
            data.habitEntries.forEach { entry ->
                writer.append("Habit Entry,${entry.date},${getHabitTitle(data.habits, entry.habitId)},${entry.completedValue},times,${entry.notes}\n")
            }
            
            // Export mood entries
            data.moodEntries.forEach { entry ->
                writer.append("Mood,${entry.date},Mood Entry,${entry.moodValue},scale,${entry.notes}\n")
            }
            
            // Export sleep entries
            data.sleepEntries.forEach { entry ->
                writer.append("Sleep,${entry.date},Sleep Entry,${entry.totalSleepHours},hours,${entry.notes}\n")
            }
            
            // Export exercise entries
            data.exerciseEntries.forEach { entry ->
                writer.append("Exercise,${entry.date},${entry.exerciseType.displayName},${entry.duration},minutes,${entry.notes}\n")
            }
            
            // Export nutrition entries
            data.nutritionEntries.forEach { entry ->
                writer.append("Nutrition,${entry.date},${entry.mealType.displayName},${entry.totalCalories},calories,${entry.notes}\n")
            }
            
            // Export hydration entries
            data.hydrationEntries.forEach { entry ->
                writer.append("Hydration,${entry.date},${entry.drinkType.displayName},${entry.amount},ml,${entry.notes}\n")
            }
        }
        
        return file
    }
    
    fun exportToJSON(data: WellnessDataExport): File {
        val fileName = "wellness_data_${dateFormat.format(Date())}.json"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        
        val gson = com.google.gson.GsonBuilder()
            .setPrettyPrinting()
            .create()
        
        FileWriter(file).use { writer ->
            gson.toJson(data, writer)
        }
        
        return file
    }
    
    private fun generateReportData(
        weekStart: String,
        weekEnd: String,
        data: WellnessDataExport
    ): ReportData {
        val habitsInPeriod = data.habitEntries.filter { entry ->
            entry.date >= weekStart && entry.date <= weekEnd
        }
        
        val moodInPeriod = data.moodEntries.filter { entry ->
            entry.date >= weekStart && entry.date <= weekEnd
        }
        
        val sleepInPeriod = data.sleepEntries.filter { entry ->
            entry.date >= weekStart && entry.date <= weekEnd
        }
        
        val exerciseInPeriod = data.exerciseEntries.filter { entry ->
            entry.date >= weekStart && entry.date <= weekEnd
        }
        
        val nutritionInPeriod = data.nutritionEntries.filter { entry ->
            entry.date >= weekStart && entry.date <= weekEnd
        }
        
        val hydrationInPeriod = data.hydrationEntries.filter { entry ->
            entry.date >= weekStart && entry.date <= weekEnd
        }
        
        val totalHabitsCompleted = habitsInPeriod.count { entry ->
            val habit = data.habits.find { it.id == entry.habitId }
            habit != null && entry.completedValue >= habit.targetValue
        }
        
        val totalHabitsPlanned = habitsInPeriod.size
        val averageMood = if (moodInPeriod.isNotEmpty()) {
            moodInPeriod.map { it.moodValue }.average()
        } else 0.0
        
        val totalSleepHours = sleepInPeriod.sumOf { it.totalSleepHours }
        val totalExerciseMinutes = exerciseInPeriod.sumOf { it.duration }
        val totalHydrationMl = hydrationInPeriod.sumOf { it.amount }
        val totalCaloriesConsumed = nutritionInPeriod.sumOf { it.totalCalories }
        val totalCaloriesBurned = exerciseInPeriod.sumOf { it.caloriesBurned ?: 0 }
        
        val topPerformingHabits = data.habits
            .map { habit ->
                val entries = habitsInPeriod.filter { it.habitId == habit.id }
                val completionRate = if (entries.isNotEmpty()) {
                    entries.count { it.completedValue >= habit.targetValue }.toDouble() / entries.size
                } else 0.0
                habit.title to completionRate
            }
            .sortedByDescending { it.second }
            .take(5)
            .map { it.first }
        
        val insights = generateInsights(
            totalHabitsCompleted, totalHabitsPlanned, averageMood,
            totalSleepHours, totalExerciseMinutes, totalHydrationMl
        )
        
        return ReportData(
            period = "$weekStart to $weekEnd",
            totalHabitsCompleted = totalHabitsCompleted,
            totalHabitsPlanned = totalHabitsPlanned,
            averageMood = averageMood,
            totalSleepHours = totalSleepHours,
            totalExerciseMinutes = totalExerciseMinutes,
            totalHydrationMl = totalHydrationMl,
            totalCaloriesConsumed = totalCaloriesConsumed,
            totalCaloriesBurned = totalCaloriesBurned,
            topPerformingHabits = topPerformingHabits,
            insights = insights,
            habitsData = habitsInPeriod,
            moodData = moodInPeriod,
            sleepData = sleepInPeriod,
            exerciseData = exerciseInPeriod,
            nutritionData = nutritionInPeriod,
            hydrationData = hydrationInPeriod
        )
    }
    
    private fun generateMonthlyReportData(
        month: String,
        data: WellnessDataExport
    ): ReportData {
        // Filter data for the specified month
        val monthStart = "$month-01"
        val monthEnd = "$month-31" // Simplified, should calculate actual end date
        
        return generateReportData(monthStart, monthEnd, data)
    }
    
    private fun createPDFReport(reportData: ReportData): File {
        val fileName = "wellness_report_${dateFormat.format(Date())}.txt"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        
        FileWriter(file).use { writer ->
            writer.append("WELLNESS TRACKER REPORT\n")
            writer.append("=" * 50 + "\n")
            writer.append("Period: ${reportData.period}\n")
            writer.append("Generated: ${dateTimeFormat.format(Date())}\n\n")
            
            writer.append("SUMMARY\n")
            writer.append("-" * 20 + "\n")
            writer.append("Habits Completed: ${reportData.totalHabitsCompleted}/${reportData.totalHabitsPlanned}\n")
            writer.append("Average Mood: ${String.format("%.1f", reportData.averageMood)}/5\n")
            writer.append("Total Sleep: ${String.format("%.1f", reportData.totalSleepHours)} hours\n")
            writer.append("Total Exercise: ${reportData.totalExerciseMinutes} minutes\n")
            writer.append("Total Hydration: ${reportData.totalHydrationMl} ml\n")
            writer.append("Calories Consumed: ${reportData.totalCaloriesConsumed}\n")
            writer.append("Calories Burned: ${reportData.totalCaloriesBurned}\n\n")
            
            writer.append("TOP PERFORMING HABITS\n")
            writer.append("-" * 25 + "\n")
            reportData.topPerformingHabits.forEachIndexed { index, habit ->
                writer.append("${index + 1}. $habit\n")
            }
            writer.append("\n")
            
            writer.append("INSIGHTS\n")
            writer.append("-" * 10 + "\n")
            reportData.insights.forEach { insight ->
                writer.append("• $insight\n")
            }
            writer.append("\n")
            
            writer.append("DETAILED BREAKDOWN\n")
            writer.append("-" * 20 + "\n")
            
            if (reportData.habitsData.isNotEmpty()) {
                writer.append("HABIT ENTRIES:\n")
                reportData.habitsData.forEach { entry ->
                    writer.append("${entry.date}: ${entry.completedValue} times - ${entry.notes}\n")
                }
                writer.append("\n")
            }
            
            if (reportData.moodData.isNotEmpty()) {
                writer.append("MOOD ENTRIES:\n")
                reportData.moodData.forEach { entry ->
                    writer.append("${entry.date}: ${entry.moodValue}/5 - ${entry.notes}\n")
                }
                writer.append("\n")
            }
            
            if (reportData.sleepData.isNotEmpty()) {
                writer.append("SLEEP ENTRIES:\n")
                reportData.sleepData.forEach { entry ->
                    writer.append("${entry.date}: ${String.format("%.1f", entry.totalSleepHours)} hours\n")
                }
                writer.append("\n")
            }
            
            if (reportData.exerciseData.isNotEmpty()) {
                writer.append("EXERCISE ENTRIES:\n")
                reportData.exerciseData.forEach { entry ->
                    writer.append("${entry.date}: ${entry.exerciseType.displayName} - ${entry.duration} minutes\n")
                }
                writer.append("\n")
            }
            
            if (reportData.nutritionData.isNotEmpty()) {
                writer.append("NUTRITION ENTRIES:\n")
                reportData.nutritionData.forEach { entry ->
                    writer.append("${entry.date}: ${entry.mealType.displayName} - ${entry.totalCalories} calories\n")
                }
                writer.append("\n")
            }
            
            if (reportData.hydrationData.isNotEmpty()) {
                writer.append("HYDRATION ENTRIES:\n")
                reportData.hydrationData.forEach { entry ->
                    writer.append("${entry.date}: ${entry.drinkType.displayName} - ${entry.amount} ml\n")
                }
                writer.append("\n")
            }
        }
        
        return file
    }
    
    private fun generateInsights(
        habitsCompleted: Int,
        totalHabits: Int,
        averageMood: Double,
        totalSleepHours: Double,
        totalExerciseMinutes: Int,
        totalHydrationMl: Int
    ): List<String> {
        val insights = mutableListOf<String>()
        
        val habitCompletionRate = if (totalHabits > 0) {
            (habitsCompleted.toDouble() / totalHabits) * 100
        } else 0.0
        
        when {
            habitCompletionRate >= 80 -> insights.add("Excellent habit completion rate! Keep up the great work!")
            habitCompletionRate >= 60 -> insights.add("Good habit completion rate. Try to be more consistent.")
            habitCompletionRate >= 40 -> insights.add("Moderate habit completion rate. Consider reducing the number of habits.")
            else -> insights.add("Low habit completion rate. Focus on building one habit at a time.")
        }
        
        when {
            averageMood >= 4 -> insights.add("Great mood this period! Whatever you're doing, keep it up!")
            averageMood >= 3 -> insights.add("Good mood overall. Consider what activities boost your mood.")
            averageMood >= 2 -> insights.add("Mood could be better. Try adding more mood-boosting activities.")
            else -> insights.add("Mood seems low. Consider talking to someone or seeking professional help.")
        }
        
        val avgSleepPerDay = totalSleepHours / 7
        when {
            avgSleepPerDay >= 7.5 -> insights.add("Great sleep duration! You're getting enough rest.")
            avgSleepPerDay >= 6.5 -> insights.add("Good sleep duration. Try to maintain consistent sleep schedule.")
            avgSleepPerDay >= 5.5 -> insights.add("Moderate sleep duration. Consider going to bed earlier.")
            else -> insights.add("Low sleep duration. Prioritize getting more sleep for better health.")
        }
        
        val avgExercisePerDay = totalExerciseMinutes / 7
        when {
            avgExercisePerDay >= 30 -> insights.add("Excellent exercise routine! You're meeting daily recommendations.")
            avgExercisePerDay >= 20 -> insights.add("Good exercise routine. Try to increase intensity or duration.")
            avgExercisePerDay >= 10 -> insights.add("Moderate exercise routine. Consider adding more activities.")
            else -> insights.add("Low exercise activity. Try to incorporate more movement into your day.")
        }
        
        val avgHydrationPerDay = totalHydrationMl / 7
        when {
            avgHydrationPerDay >= 2000 -> insights.add("Great hydration! You're drinking enough water.")
            avgHydrationPerDay >= 1500 -> insights.add("Good hydration. Try to drink a bit more water.")
            avgHydrationPerDay >= 1000 -> insights.add("Moderate hydration. Consider increasing water intake.")
            else -> insights.add("Low hydration. Make sure to drink more water throughout the day.")
        }
        
        return insights
    }
    
    private fun getHabitTitle(habits: List<Habit>, habitId: String): String {
        return habits.find { it.id == habitId }?.title ?: "Unknown Habit"
    }
    
    private operator fun String.times(n: Int): String {
        return this.repeat(n)
    }
    
    data class ReportData(
        val period: String,
        val totalHabitsCompleted: Int,
        val totalHabitsPlanned: Int,
        val averageMood: Double,
        val totalSleepHours: Double,
        val totalExerciseMinutes: Int,
        val totalHydrationMl: Int,
        val totalCaloriesConsumed: Int,
        val totalCaloriesBurned: Int,
        val topPerformingHabits: List<String>,
        val insights: List<String>,
        val habitsData: List<HabitEntry>,
        val moodData: List<MoodEntry>,
        val sleepData: List<SleepEntry>,
        val exerciseData: List<ExerciseEntry>,
        val nutritionData: List<NutritionEntry>,
        val hydrationData: List<HydrationEntry>
    )
}
