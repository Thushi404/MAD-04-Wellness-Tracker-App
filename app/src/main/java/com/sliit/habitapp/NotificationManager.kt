package com.sliit.habitapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sliit.habitapp.data.Habit

class NotificationManager(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID = "wellness_notifications"
        const val CHANNEL_NAME = "Wellness Notifications"
        const val CHANNEL_DESCRIPTION = "Notifications for habit reminders and wellness tracking"
        
        const val NOTIFICATION_ID_HABIT = 1001
        const val NOTIFICATION_ID_TEST = 1002
        const val NOTIFICATION_ID_HYDRATION = 1003
        const val NOTIFICATION_ID_SLEEP = 1004
    }
    
    fun createNotificationChannel() {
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
    
    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Permission not required for older versions
        }
    }
    
    fun showHabitReminder(habit: Habit) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_habits)
            .setContentTitle("Habit Reminder")
            .setContentText("Time for: ${habit.title}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Don't forget to complete your habit: ${habit.title}\n\n${habit.description}"))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_HABIT + habit.id.hashCode(), notification)
                }
                showNotification()
            }
        }
    }
    
    fun showTestNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wellness_3)
            .setContentTitle("Test Notification")
            .setContentText("This is a test notification from WellnessTracker!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("🎉 Notifications are working perfectly!\n\nThis test notification was triggered instantly to verify the notification system."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_TEST, notification)
                }
                showNotification()
            }
        }
    }
    
    fun showHydrationReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_hydration)
            .setContentTitle("Hydration Reminder")
            .setContentText("Time to drink some water! 💧")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Stay hydrated! It's time to drink some water.\n\nProper hydration is essential for your wellness journey."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_HYDRATION, notification)
                }
                showNotification()
            }
        }
    }
    
    fun showSleepReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wellness_1)
            .setContentTitle("Sleep Reminder")
            .setContentText("Time to wind down for better sleep 😴")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Good sleep is crucial for your wellness. Time to start winding down for a restful night.\n\nTry to get 7-9 hours of quality sleep."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_SLEEP, notification)
                }
                showNotification()
            }
        }
    }
    
    fun cancelAllNotifications() {
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancelAll()
    }
}
