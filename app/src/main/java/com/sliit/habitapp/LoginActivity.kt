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

class LoginActivity : AppCompatActivity() {
// shared preferences
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<TextInputEditText>(R.id.etUsernameLogin)
        val etPassword = findViewById<TextInputEditText>(R.id.etPasswordLogin)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val btnGoogleLogin = findViewById<MaterialButton>(R.id.btnGoogleLogin)
        val tvGoToSignup = findViewById<TextView>(R.id.tvGoToSignup)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)

        applyRoundedCorners(etUsername)
        applyRoundedCorners(etPassword)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        btnLogin.setOnClickListener {
            val enteredUsername = etUsername.text.toString().trim()
            val enteredPassword = etPassword.text.toString().trim()

            when {
                enteredUsername.isEmpty() -> {
                    etUsername.error = "Email is required"
                }
                !Patterns.EMAIL_ADDRESS.matcher(enteredUsername).matches() -> {
                    etUsername.error = "Invalid email format"
                }
                enteredPassword.isEmpty() -> {
                    etPassword.error = "Password is required"
                }
                else -> {
                    val savedUsername = prefs.getString("username", null)
                    val savedPassword = prefs.getString("password", null)

                    if (enteredUsername == savedUsername && enteredPassword == savedPassword) {
                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnGoogleLogin.setOnClickListener {
            Toast.makeText(this, "Google Sign In coming soon", Toast.LENGTH_SHORT).show()
        }

        //Navigation to Sign Up
        tvGoToSignup.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot password feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyRoundedCorners(editText: TextInputEditText) {
        val drawable = GradientDrawable().apply {
            setColor(0x33FFFFFF)
            cornerRadius = 16f
            setStroke(1, 0x66FFFFFF)
        }
        editText.background = drawable
    }
}
