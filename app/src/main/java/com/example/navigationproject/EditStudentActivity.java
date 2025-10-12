package com.example.navigationproject;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

// Import UserDataSource instead of ViewModel
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;

public class EditStudentActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etPhone;
    private Spinner spinnerGender;
    private Button btnSaveChanges;

    // --- Replace ViewModel with UserDataSource ---
    private UserDataSource userDataSource;
    private Student studentToEdit;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        // --- Initialize UserDataSource ---
        userDataSource = new UserDataSource(this);

        initializeViews();
        setupGenderSpinner();

        // Get the student object passed from StudentDetailActivity
        studentToEdit = (Student) getIntent().getSerializableExtra("STUDENT_TO_EDIT");

        if (studentToEdit != null) {
            populateFields();
        }

        setupListeners();
    }

    // --- Add onDestroy to close the database connection ---
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }

    private void initializeViews() {
        etUsername = findViewById(R.id.username);
        etEmail = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);
        etPhone = findViewById(R.id.phone);
        spinnerGender = findViewById(R.id.spinner_gender);
        btnSaveChanges = findViewById(R.id.btn_save_changes);
    }

    private void setupGenderSpinner() {
        String[] genders = {"Male", "Female", "Other", "Prefer not to say"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
    }

    private void populateFields() {
        etUsername.setText(studentToEdit.getUsername());
        etEmail.setText(studentToEdit.getEmail());
        etPassword.setText(studentToEdit.getPassword());
        etPhone.setText(studentToEdit.getPhone());

        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerGender.getAdapter();
        int position = adapter.getPosition(studentToEdit.getGender());
        spinnerGender.setSelection(position);
    }

    private void setupListeners() {
        btnSaveChanges.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String gender = spinnerGender.getSelectedItem().toString();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "All fields are required.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update the student object with the new values
            studentToEdit.setUsername(username);
            studentToEdit.setEmail(email);
            studentToEdit.setPassword(password);
            studentToEdit.setPhone(phone);
            studentToEdit.setGender(gender);

            // --- Use UserDataSource to update the student in the database ---
            int result = userDataSource.updateStudent(studentToEdit);

            if (result > 0) {
                Toast.makeText(this, "Changes Saved!", Toast.LENGTH_SHORT).show();
                finish(); // Close the edit activity and go back to the details screen
            } else {
                Toast.makeText(this, "Failed to save changes.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
