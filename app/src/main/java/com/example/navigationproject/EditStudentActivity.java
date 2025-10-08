package com.example.navigationproject;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.navigationproject.model.Student;
import com.example.navigationproject.viewmodel.StudentViewModel;

public class EditStudentActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etPhone;
    private Spinner spinnerGender;
    private Button btnSaveChanges;

    private StudentViewModel mStudentViewModel;
    private Student studentToEdit;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Use the new layout file
        setContentView(R.layout.activity_edit_student);

        mStudentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        initializeViews();
        setupGenderSpinner();

        // Get the student object passed from StudentDetailActivity
        studentToEdit = (Student) getIntent().getSerializableExtra("STUDENT_TO_EDIT");

        if (studentToEdit != null) {
            populateFields();
        }

        setupListeners();
    }

    private void initializeViews() {
        etUsername = findViewById(R.id.username);
        etEmail = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);
        etPhone = findViewById(R.id.phone);
        spinnerGender = findViewById(R.id.spinner_gender);
        // Use the new button ID from your layout
        btnSaveChanges = findViewById(R.id.btn_save_changes);
    }

    private void setupGenderSpinner() {
        String[] genders = {"Male", "Female", "Other", "Prefer not to say"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
    }

    // New method to fill the form with the student's current data
    private void populateFields() {
        etUsername.setText(studentToEdit.getUsername());
        etEmail.setText(studentToEdit.getEmail());
        etPassword.setText(studentToEdit.getPassword());
        etPhone.setText(studentToEdit.getPhone());

        // Set the spinner to the student's gender
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerGender.getAdapter();
        int position = adapter.getPosition(studentToEdit.getGender());
        spinnerGender.setSelection(position);
    }

    private void setupListeners() {
        btnSaveChanges.setOnClickListener(v -> {
            // Get the updated values from the fields
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String gender = spinnerGender.getSelectedItem().toString();

            // Update the student object with the new values
            studentToEdit.setUsername(username);
            studentToEdit.setEmail(email);
            studentToEdit.setPassword(password);
            studentToEdit.setPhone(phone);
            studentToEdit.setGender(gender);

            // Use the ViewModel to update the student in the database
            mStudentViewModel.update(studentToEdit);

            Toast.makeText(this, "Changes Saved!", Toast.LENGTH_SHORT).show();
            finish(); // Close the edit activity and go back to the details screen
        });
    }
}
