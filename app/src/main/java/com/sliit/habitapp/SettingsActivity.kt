package com.sliit.habitapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.button.MaterialButton

class SettingsActivity : AppCompatActivity() {
    
    private lateinit var toolbar: MaterialToolbar
    private lateinit var cardProfile: MaterialCardView
    private lateinit var switchNotifications: SwitchMaterial
    private lateinit var switchDarkMode: SwitchMaterial
    private lateinit var cardDataExport: MaterialCardView
    private lateinit var cardHelp: MaterialCardView
    private lateinit var cardAbout: MaterialCardView
    private lateinit var cardLogout: MaterialCardView
    private lateinit var btnTestNotification: MaterialButton
    private lateinit var btnTestHydration: MaterialButton
    private lateinit var btnTestSleep: MaterialButton
    
    private lateinit var notificationManager: NotificationManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        initViews()
        setupToolbar()
        setupNotificationManager()
        setupClickListeners()
        loadSettings()
    }
    
    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        cardProfile = findViewById(R.id.cardProfile)
        switchNotifications = findViewById(R.id.switchNotifications)
        switchDarkMode = findViewById(R.id.switchDarkMode)
        cardDataExport = findViewById(R.id.cardDataExport)
        cardHelp = findViewById(R.id.cardHelp)
        cardAbout = findViewById(R.id.cardAbout)
        cardLogout = findViewById(R.id.cardLogout)
        btnTestNotification = findViewById(R.id.btnTestNotification)
        btnTestHydration = findViewById(R.id.btnTestHydration)
        btnTestSleep = findViewById(R.id.btnTestSleep)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"
    }
    
    private fun setupNotificationManager() {
        notificationManager = NotificationManager(this)
        notificationManager.createNotificationChannel()
    }
    
    private fun setupClickListeners() {
        // Profile Settings
        cardProfile.setOnClickListener {
            // TODO: Navigate to profile settings
        }
        
        // Notifications - Navigate to notification settings
        switchNotifications.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }
        
        // Dark Mode
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
        
        // Data Export
        cardDataExport.setOnClickListener {
            // TODO: Navigate to data export
        }
        
        // Help & Support
        cardHelp.setOnClickListener {
            // TODO: Navigate to help
        }
        
        // About
        cardAbout.setOnClickListener {
            // TODO: Navigate to about
        }
        
        // Logout
        cardLogout.setOnClickListener {
            showLogoutDialog()
        }
        
        // Notification Testing Buttons
        btnTestNotification.setOnClickListener {
            notificationManager.showTestNotification()
        }
        
        btnTestHydration.setOnClickListener {
            notificationManager.showHydrationReminder()
        }
        
        btnTestSleep.setOnClickListener {
            notificationManager.showSleepReminder()
        }
    }
    
    private fun loadSettings() {
        // Load saved preferences
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        
        // Load notification setting
        switchNotifications.isChecked = prefs.getBoolean("notifications_enabled", true)
        
        // Load dark mode setting
        val isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        switchDarkMode.isChecked = isDarkMode
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun saveSettings() {
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        val editor = prefs.edit()
        
        editor.putBoolean("notifications_enabled", switchNotifications.isChecked)
        editor.apply()
    }
    
    override fun onPause() {
        super.onPause()
        saveSettings()
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun performLogout() {
        // Clear user authentication data
        val userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        userPrefs.edit().clear().apply()
        
        // Navigate to login screen
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}