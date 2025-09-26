package com.example.navigationproject

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Get references to UI elements
        val tvWelcome = findViewById<TextView>(R.id.tv_welcome)
        val tvUsername = findViewById<TextView>(R.id.tv_username)
        val tvEmail = findViewById<TextView>(R.id.tv_email)
        val cardProfile = findViewById<MaterialCardView>(R.id.card_view_profile)
        val cardSettings = findViewById<MaterialCardView>(R.id.card_settings)
        val cardUserProfile = findViewById<MaterialCardView>(R.id.card_user_profile) // Add android:id="@+id/card_user_profile" to the user profile MaterialCardView in XML

        // Set user data
        val username = intent.getStringExtra("USERNAME") ?: "User"
        val email = intent.getStringExtra("EMAIL") ?: "No email"
        tvWelcome.text = "Welcome, $username!"
        tvUsername.text = username
        tvEmail.text = email

        // Set custom gradient background on cards (optional, if you want to use card_background.xml)
        val gradientDrawable = ContextCompat.getDrawable(this, R.drawable.card_background) as GradientDrawable
        cardUserProfile.background = gradientDrawable
        cardProfile.background = gradientDrawable
        cardSettings.background = gradientDrawable

        // Set click listeners for dashboard cards
        cardProfile.setOnClickListener {
            Toast.makeText(this, "View Profile clicked", Toast.LENGTH_SHORT).show()
        }
        cardSettings.setOnClickListener {
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show()
        }
    }
}