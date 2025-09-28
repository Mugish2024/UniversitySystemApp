package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText; // Use EditText since that's in the XML
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    // These are the variable declarations for the UI elements
    private EditText etUsername;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnSignUp;
    private TextView tvLoginLink;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Correctly reference the layout file name: 'activity_signup.xml'
        setContentView(R.layout.activity_signup);

        // Initialize UI elements using the IDs from your XML file
        etUsername = findViewById(R.id.username);
        etEmail = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);
        etConfirmPassword = findViewById(R.id.confirm_password);
        btnSignUp = findViewById(R.id.btn_signup);
        tvLoginLink = findViewById(R.id.login_link);

        // Set click listener for the Sign-Up button
        btnSignUp.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            // Basic validation for all fields
            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if passwords match
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- Dummy Registration Logic ---
            // In a real app, you would save this data.
            Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show();

            // Navigate to HomeActivity, passing the new user's data
            Intent intent = new Intent(SignUpActivity.this, HomeActivity.class);
            intent.putExtra("USERNAME", username);
            intent.putExtra("EMAIL", email);

            // Clear the back stack and start HomeActivity
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Set click listener to navigate back to the Login screen
        tvLoginLink.setOnClickListener(v -> {
            // Navigate back to LoginActivity
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }
}
