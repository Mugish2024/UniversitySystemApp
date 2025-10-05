package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;

public class SignUpActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword, etPhone;
    private Spinner spinnerGender;
    private Button btnSignUp;
    private TextView tvLoginLink;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize UI elements
        initializeViews();

        // Setup gender spinner
        setupGenderSpinner();

        // Setup button listeners
        setupListeners();
    }

    private void initializeViews() {
        etUsername = findViewById(R.id.username);
        etEmail = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);
        etConfirmPassword = findViewById(R.id.confirm_password);
        etPhone = findViewById(R.id.phone);
        spinnerGender = findViewById(R.id.spinner_gender);
        btnSignUp = findViewById(R.id.btn_signup);
        tvLoginLink = findViewById(R.id.login_link);
    }

    private void setupGenderSpinner() {
        // Create gender options
        String[] genders = {"Select Gender", "Male", "Female", "Other", "Prefer not to say"};

        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genders
        );

        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
    }

    private void setupListeners() {
        btnSignUp.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String gender = spinnerGender.getSelectedItem().toString();

            // Validation
            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (gender.equals("Select Gender")) {
                Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (phone.length() < 10) {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create the new student object with ALL fields
            Student newStudent = new Student(username, email, password, confirmPassword, gender, phone);

            // Add the new student to our shared list
            UserDataSource.registeredUsers.add(newStudent);

            Toast.makeText(this, "Registration Successful for: " + newStudent.getUsername(), Toast.LENGTH_SHORT).show();

            // Navigate to HomeActivity
            Intent intent = new Intent(SignUpActivity.this, HomeActivity.class);
            intent.putExtra("LOGGED_IN_STUDENT", newStudent);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }
}