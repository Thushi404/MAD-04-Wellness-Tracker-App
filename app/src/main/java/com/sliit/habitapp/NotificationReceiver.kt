package com.sliit.habitapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationReceiver : BroadcastReceiver() {
    
    companion object {
        const val CHANNEL_ID = "wellness_reminders"
        const val CHANNEL_NAME = "Wellness Reminders"
        const val CHANNEL_DESCRIPTION = "Notifications for wellness reminders"
        
        const val EXTRA_NOTIFICATION_TYPE = "notification_type"
        const val EXTRA_TITLE = "title"
        const val EXTRA_MESSAGE = "message"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        
        // Notification types
        const val TYPE_HABIT_REMINDER = "habit_reminder"
        const val TYPE_HYDRATION_REMINDER = "hydration_reminder"
        const val TYPE_SLEEP_REMINDER = "sleep_reminder"
        const val TYPE_EXERCISE_REMINDER = "exercise_reminder"
        const val TYPE_MOOD_REMINDER = "mood_reminder"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        val notificationType = intent.getStringExtra(EXTRA_NOTIFICATION_TYPE) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Wellness Reminder"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Time for your wellness activity!"
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1000)
        
        createNotificationChannel(context)
        showNotification(context, notificationType, title, message, notificationId)
    }
    
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun showNotification(
        context: Context,
        notificationType: String,
        title: String,
        message: String,
        notificationId: Int
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val iconRes = when (notificationType) {
            TYPE_HABIT_REMINDER -> R.drawable.ic_habits
            TYPE_HYDRATION_REMINDER -> R.drawable.ic_wellness_1
            TYPE_SLEEP_REMINDER -> R.drawable.ic_wellness_3
            TYPE_EXERCISE_REMINDER -> R.drawable.ic_wellness_2
            TYPE_MOOD_REMINDER -> R.drawable.ic_mood
            else -> R.drawable.ic_notifications
        }
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(notificationId, notification)
            } catch (e: SecurityException) {
                // Handle permission issues
                e.printStackTrace()
            }
        }
    }
}
