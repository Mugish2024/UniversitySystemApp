package com.example.navigationproject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class StudentDetailActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentId, tvUsername, tvEmail, tvPassword, tvGender, tvPhone;
    private Button btnBack, btnEdit;

    private String studentEmail, studentPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        // Initialize views
        initializeViews();

        // Get data from intent
        getIntentData();

        // Setup click listeners for phone and email
        setupClickableFields();

        // Setup button listeners
        setupButtonListeners();
    }

    private void initializeViews() {
        tvStudentName = findViewById(R.id.tv_student_name);
        tvStudentId = findViewById(R.id.tv_student_id);
        tvUsername = findViewById(R.id.tv_username);
        tvEmail = findViewById(R.id.tv_email);
        tvPassword = findViewById(R.id.tv_password);
        tvGender = findViewById(R.id.tv_gender);
        tvPhone = findViewById(R.id.tv_phone);
        btnBack = findViewById(R.id.btn_back);
        btnEdit = findViewById(R.id.btn_edit);
    }

    private void getIntentData() {
        Intent intent = getIntent();

        if (intent != null) {
            String studentId = intent.getStringExtra("STUDENT_ID");
            String username = intent.getStringExtra("STUDENT_USERNAME");
            String password = intent.getStringExtra("STUDENT_PASSWORD");
            String gender = intent.getStringExtra("STUDENT_GENDER");
            String email = intent.getStringExtra("STUDENT_EMAIL");
            String phone = intent.getStringExtra("STUDENT_PHONE");

            // Store email and phone for click actions
            this.studentEmail = email;
            this.studentPhone = phone;

            // Update UI with student data
            tvStudentName.setText(username);
            tvStudentId.setText("ID: " + studentId);
            tvUsername.setText(username);
            tvEmail.setText(email);
            tvPassword.setText(password);
            tvGender.setText(gender);
            tvPhone.setText(phone);
        }
    }

    private void setupClickableFields() {
        // Make Phone clickable - Launch dialer
        tvPhone.setOnClickListener(v -> {
            if (studentPhone != null && !studentPhone.isEmpty() && !studentPhone.equals("Not provided")) {
                // Create intent to launch dialer with the phone number
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + studentPhone));

                // Verify that there's an app to handle this intent
                if (dialIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(dialIntent);
                } else {
                    Toast.makeText(this, "No dialer app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Make Email clickable - Launch email app
        tvEmail.setOnClickListener(v -> {
            if (studentEmail != null && !studentEmail.isEmpty()) {
                // Create intent to launch email app
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + studentEmail));

                // Optional: Add subject and body
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Hello from Student App");
                emailIntent.putExtra(Intent.EXTRA_TEXT, "Dear " + tvStudentName.getText() + ",\n\n");

                // Verify that there's an app to handle this intent
                if (emailIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(emailIntent);
                } else {
                    Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Add visual feedback to show these are clickable
        tvPhone.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        tvEmail.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));

        // You can also add underline or other visual cues
        // tvPhone.setPaintFlags(tvPhone.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        // tvEmail.setPaintFlags(tvEmail.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }

    private void setupButtonListeners() {
        btnBack.setOnClickListener(v -> {
            finish(); // Go back to previous activity
        });

        btnEdit.setOnClickListener(v -> {
            // You can implement edit functionality later
            Toast.makeText(this, "Edit feature coming soon!", Toast.LENGTH_SHORT).show();
        });
    }
}