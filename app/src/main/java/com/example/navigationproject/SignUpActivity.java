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
import androidx.lifecycle.ViewModelProvider; // 1. Import ViewModelProvider

import com.example.navigationproject.model.Student;
// import com.example.navigationproject.model.UserDataSource; // 2. Remove the old data source
import com.example.navigationproject.viewmodel.StudentViewModel; // 3. Import the ViewModel

public class SignUpActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword, etPhone;
    private Spinner spinnerGender;
    private Button btnSignUp;
    private TextView tvLoginLink;

    // 4. Declare the ViewModel
    private StudentViewModel mStudentViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // 5. Initialize the ViewModel
        mStudentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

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
        String[] genders = {"Select Gender", "Male", "Female", "Other", "Prefer not to say"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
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

            if (!validateInput(username, email, password, confirmPassword, phone, gender)) {
                return; // Stop if validation fails
            }

            // 6. Use the static 'create' method from your Student model
            //    This creates a new student with a unique ID.
            Student newStudent = Student.create(username, email, password, gender, phone);

            // 7. Use the ViewModel to insert the student into the database.
            //    This automatically runs on a background thread.
            mStudentViewModel.insert(newStudent);

            // Old code removed: UserDataSource.registeredUsers.add(newStudent);

            Toast.makeText(this, "Registration Successful for: " + newStudent.getUsername(), Toast.LENGTH_SHORT).show();

            // Navigate to HomeActivity or LoginActivity
            // After signing up, it's better to go to the login screen
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            // Clear the activity stack so the user can't go back to the signup page
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    // It's good practice to move validation logic into its own method
    private boolean validateInput(String username, String email, String password, String confirmPassword, String phone, String gender) {
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (gender.equals("Select Gender")) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (phone.length() < 10) {
            Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
}
