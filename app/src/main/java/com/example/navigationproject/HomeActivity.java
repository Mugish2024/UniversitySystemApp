package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    private UserDataSource userDataSource;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize database
        userDataSource = new UserDataSource(this);

        // Initialize all views from the new layout
        initializeViews();

        // Welcome the logged-in user
        displayWelcomeMessage();
    }

    private void initializeViews() {
        // --- Get the views from the new layout ---
        MaterialCardView cardViewStudents = findViewById(R.id.card_view_students);
        MaterialCardView cardViewFaculties = findViewById(R.id.card_view_faculties);
        MaterialCardView cardViewCourses = findViewById(R.id.card_view_courses);
        MaterialCardView cardSettings = findViewById(R.id.card_settings);
        Button btnLogout = findViewById(R.id.btn_logout);

        // --- Set up click listeners for the dashboard cards ---
        cardViewStudents.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, StudentListActivity.class);
            startActivity(intent);
        });

        cardViewFaculties.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FacultyListActivity.class);
            startActivity(intent);
        });

        cardViewCourses.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CourseListActivity.class);
            startActivity(intent);
        });

        cardSettings.setOnClickListener(v -> {
            // You can implement a settings activity later if you want
            Toast.makeText(HomeActivity.this, "Settings clicked!", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            // Navigate back to LoginActivity and clear the task stack
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        });
    }

    private void displayWelcomeMessage() {
        TextView tvWelcome = findViewById(R.id.tv_welcome);
        TextView tvUsername = findViewById(R.id.tv_username);
        TextView tvEmail = findViewById(R.id.tv_email);

        // Get the logged-in student from the intent
        Student loggedInStudent = (Student) getIntent().getSerializableExtra("LOGGED_IN_STUDENT");

        if (loggedInStudent != null) {
            tvWelcome.setText("Welcome, " + loggedInStudent.getUsername() + "!");
            tvUsername.setText(loggedInStudent.getUsername());
            tvEmail.setText(loggedInStudent.getEmail());
        } else {
            // Fallback if no student data is passed
            tvWelcome.setText("Welcome!");
            tvUsername.setText("Guest User");
            tvEmail.setText("No email available");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }
}
