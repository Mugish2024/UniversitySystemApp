package com.example.navigationproject;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Get references to UI elements
        TextView tvWelcome = findViewById(R.id.tv_welcome);
        TextView tvUsername = findViewById(R.id.tv_username);
        TextView tvEmail = findViewById(R.id.tv_email);
        MaterialCardView cardProfile = findViewById(R.id.card_view_profile);
        MaterialCardView cardSettings = findViewById(R.id.card_settings);
        MaterialCardView cardUserProfile = findViewById(R.id.card_user_profile);

        // Get user data from Intent
        String username = getIntent().getStringExtra("USERNAME");
        if (username == null) {
            username = "User";
        }

        String email = getIntent().getStringExtra("EMAIL");
        if (email == null) {
            email = "No email";
        }

        // Set user data
        tvWelcome.setText("Welcome, " + username + "!");
        tvUsername.setText(username);
        tvEmail.setText(email);

        // Set custom gradient background on cards
        GradientDrawable gradientDrawable = (GradientDrawable) ContextCompat.getDrawable(this, R.drawable.card_background);
        cardUserProfile.setBackground(gradientDrawable);
        cardProfile.setBackground(gradientDrawable);
        cardSettings.setBackground(gradientDrawable);

        // Set click listeners for dashboard cards
        cardProfile.setOnClickListener(v -> {
            Toast.makeText(this, "View Profile clicked", Toast.LENGTH_SHORT).show();
        });

        cardSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
        });
    }
}
