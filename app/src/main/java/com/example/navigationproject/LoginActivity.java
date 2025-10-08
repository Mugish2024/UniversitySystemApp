package com.example.navigationproject;

import android.content.Intent;
import android.content.SharedPreferences; // 1. Import SharedPreferences
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.CheckBox; // 2. Import CheckBox
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.navigationproject.database.AppDatabase;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.viewmodel.StudentViewModel;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvSignUpLink;
    private CheckBox cbRememberMe; // 3. Declare the CheckBox

    private StudentViewModel mStudentViewModel;

    // 4. Define constants for SharedPreferences
    public static final String LOGIN_PREFS = "MyLoginPrefs";
    public static final String KEY_USERNAME = "lastUsername";
    public static final String KEY_REMEMBER = "rememberUser";


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_layout);

        mStudentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        // Initialize all views, including the new CheckBox
        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btn_login);
        tvSignUpLink = findViewById(R.id.signup_link);
        cbRememberMe = findViewById(R.id.checkbox_remember_me); // Find the CheckBox

        // 5. READ from SharedPreferences when the activity starts
        loadPreferences();

        btnLogin.setOnClickListener(v -> {
            String usernameOrEmail = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (usernameOrEmail.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                Student foundStudent = mStudentViewModel.findByCredentials(usernameOrEmail, password);

                new Handler(Looper.getMainLooper()).post(() -> {
                    if (foundStudent != null) {
                        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

                        // 6. SAVE to SharedPreferences on successful login
                        savePreferences(usernameOrEmail);

                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        intent.putExtra("LOGGED_IN_STUDENT", foundStudent);
                        finish();
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        tvSignUpLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }

    private void loadPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(LOGIN_PREFS, MODE_PRIVATE);
        // Get the saved value. If it doesn't exist, default to 'false'.
        boolean shouldRemember = sharedPreferences.getBoolean(KEY_REMEMBER, false);

        if (shouldRemember) {
            // If we should remember the user, get the username and set the text
            String lastUsername = sharedPreferences.getString(KEY_USERNAME, "");
            etUsername.setText(lastUsername);
            cbRememberMe.setChecked(true); // Also check the box
        }
    }

    private void savePreferences(String username) {
        SharedPreferences sharedPreferences = getSharedPreferences(LOGIN_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        if (cbRememberMe.isChecked()) {
            // If the box is checked, save the username and the 'remember' flag as true
            editor.putBoolean(KEY_REMEMBER, true);
            editor.putString(KEY_USERNAME, username);
        } else {
            // If the box is not checked, clear the saved preferences
            editor.putBoolean(KEY_REMEMBER, false);
            editor.remove(KEY_USERNAME);
        }

        // Apply the changes to save the file
        editor.apply();
    }
}
