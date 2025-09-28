package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    // Declare UI element variables
    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvSignUpLink;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the content view to your main_layout.xml
        setContentView(R.layout.main_layout);

        // Initialize UI elements using the IDs from your XML file
        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btn_login);
        tvSignUpLink = findViewById(R.id.signup_link);

        // Set click listener for the Login button
        btnLogin.setOnClickListener(v -> {
            // Get user input and remove leading/trailing whitespace
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Basic validation to ensure fields are not empty
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- Dummy Login Logic ---
            // In a real app, you would verify credentials here.
            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

            // Navigate to HomeActivity and pass the username
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("USERNAME", username);
            // Assuming email is the same as username for this example
            intent.putExtra("EMAIL", username);
            startActivity(intent);

            // Finish LoginActivity so the user cannot navigate back to it
            finish();
        });

        // Set click listener for the "Sign up" text view
        tvSignUpLink.setOnClickListener(v -> {
            // Navigate to SignUpActivity
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }
}
