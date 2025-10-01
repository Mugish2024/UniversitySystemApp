package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource; // Import the data source

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvSignUpLink;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_layout);

        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btn_login);
        tvSignUpLink = findViewById(R.id.signup_link);

        btnLogin.setOnClickListener(v -> {
            String usernameOrEmail = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (usernameOrEmail.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- THIS IS THE CORRECTED LOGIC ---
            Student foundStudent = null;
            // Loop through our central list of registered users
            for (Student student : UserDataSource.registeredUsers) {
                // Check if the input username/email and password match a user in the list
                if ((student.getUsername().equals(usernameOrEmail) || student.getEmail().equals(usernameOrEmail))
                        && student.getPassword().equals(password)) {
                    foundStudent = student; // We found the correct user!
                    break; // Stop searching
                }
            }

            // After checking the whole list, see if we found a user
            if (foundStudent != null) {
                // SUCCESS: A matching user was found
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

                // Navigate to HomeActivity
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);

                // Pass the specific student we found to the home screen
                intent.putExtra("LOGGED_IN_STUDENT", foundStudent);
                finish();
                startActivity(intent);
            } else {
                // FAILURE: No matching user was found in the list
                Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show();
            }
            // ------------------------------------
        });

        tvSignUpLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }
}
