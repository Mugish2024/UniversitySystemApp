package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // --- Get the views ---
        TextView tvWelcome = findViewById(R.id.tv_welcome);
        TextView tvUsername = findViewById(R.id.tv_username);
        TextView tvEmail = findViewById(R.id.tv_email);
        TextView tvAllUsersList = findViewById(R.id.tv_all_users_list);
        Button btnViewStudents = findViewById(R.id.btn_view_students);

        // --- Welcome the logged-in user ---
        Student loggedInStudent = (Student) getIntent().getSerializableExtra("LOGGED_IN_STUDENT");

        if (loggedInStudent != null) {
            tvWelcome.setText("Welcome, " + loggedInStudent.getUsername() + "!");
            tvUsername.setText(loggedInStudent.getUsername());
            tvEmail.setText(loggedInStudent.getEmail());
        }

        // --- Display the list of ALL registered users ---
        if (UserDataSource.registeredUsers.isEmpty()) {
            tvAllUsersList.setText("No users have been registered yet.");
        } else {
            StringBuilder userListText = new StringBuilder("All Registered Users:\n\n");
            for (Student s : UserDataSource.registeredUsers) {
                userListText.append("• Username: ").append(s.getUsername())
                        .append(", Email: ").append(s.getEmail()).append("\n");
            }
            tvAllUsersList.setText(userListText.toString());
        }

        // --- Add navigation to StudentListActivity ---
        btnViewStudents.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, StudentListActivity.class);
            startActivity(intent);
        });

        // ... your other click listeners for cards ...
    }
}