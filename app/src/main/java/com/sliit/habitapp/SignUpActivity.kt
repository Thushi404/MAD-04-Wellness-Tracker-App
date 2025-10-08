package com.sliit.habitapp

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class SignUpActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etConfirmPassword)
        val btnSignUp = findViewById<MaterialButton>(R.id.btnSignUp)
        val tvGoToSignin = findViewById<TextView>(R.id.tvGoToSignin)

        applyRoundedCorners(etUsername)
        applyRoundedCorners(etPassword)
        applyRoundedCorners(etConfirmPassword)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        btnSignUp.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            when {
                username.isEmpty() -> {
                    etUsername.error = "Email is required"
                }
                !Patterns.EMAIL_ADDRESS.matcher(username).matches() -> {
                    etUsername.error = "Invalid email address"
                }
                password.isEmpty() -> {
                    etPassword.error = "Password is required"
                }
                password.length < 6 -> {
                    etPassword.error = "Password must be at least 6 characters"
                }
                confirmPassword.isEmpty() -> {
                    etConfirmPassword.error = "Please confirm your password"
                }
                password != confirmPassword -> {
                    etConfirmPassword.error = "Passwords do not match"
                }
                else -> {
                    // Save to SharedPreferences
                    prefs.edit().apply {
                        putString("username", username)
                        putString("password", password)
                        apply()
                    }

                    Toast.makeText(this, "Sign up successful!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
        }

        tvGoToSignin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun applyRoundedCorners(editText: TextInputEditText) {
        val drawable = GradientDrawable()
        drawable.setColor(0x33FFFFFF)
        drawable.cornerRadius = 16f
        drawable.setStroke(1, 0x66FFFFFF)
        editText.background = drawable
    }
}
