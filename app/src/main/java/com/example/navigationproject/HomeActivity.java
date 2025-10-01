package com.example.navigationproject;

import android.content.Intent;
import android.net.Uri; // <-- Important: This must be imported
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // --- 1. Find all the views by their ID ---

        // Header and User Info views
        TextView tvWelcome = findViewById(R.id.tv_welcome);
        TextView tvUsername = findViewById(R.id.tv_username);
        TextView tvEmail = findViewById(R.id.tv_email);

        // Action Card views
        MaterialCardView cardProfile = findViewById(R.id.card_view_profile);
        MaterialCardView cardSettings = findViewById(R.id.card_settings);

        // **This is the new card we added**
        MaterialCardView cardVisitWebsite = findViewById(R.id.card_visit_website);


        // --- 2. Get data from the previous activity and set it ---
        String username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = "User"; // Default value
        }
        String email = getIntent().getStringExtra("EMAIL");
        if (email == null || email.isEmpty()) {
            email = "no-email@provided.com"; // Default value
        }

        tvWelcome.setText("Welcome, " + username + "!");
        tvUsername.setText(username);
        tvEmail.setText(email);


        // --- 3. Set up all the click listeners ---

        // Listener for the Profile card
        cardProfile.setOnClickListener(v -> {
            Toast.makeText(this, "View Profile clicked", Toast.LENGTH_SHORT).show();
            // You could navigate to a ProfileActivity here later
        });

        // Listener for the Settings card
        cardSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
            // You could navigate to a SettingsActivity here later
        });

        // **Listener for the new Website card**
        cardVisitWebsite.setOnClickListener(v -> {
            // Create the implicit Intent to view something
            Intent browserIntent = new Intent(Intent.ACTION_VIEW);

            // Set the data (the URL) for the intent
            browserIntent.setData(Uri.parse("https://auca.ac.rw"));

            // Start the activity, which will open the browser
            startActivity(browserIntent);
        });
    }
}
