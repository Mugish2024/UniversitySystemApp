package com.example.navigationproject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.navigationproject.database.AppDatabase; // Import AppDatabase
import com.example.navigationproject.model.Student;
import com.example.navigationproject.viewmodel.StudentViewModel;

public class StudentDetailActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentId, tvUsername, tvEmail, tvPassword, tvGender, tvPhone;
    private Button btnBack, btnEdit, btnDelete;

    private Student currentStudent;
    private StudentViewModel mStudentViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        mStudentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        initializeViews();
        getIntentData();
        setupClickableFields();
        setupButtonListeners();
    }

    // This method is called when you return to this activity
    @Override
    protected void onResume() {
        super.onResume();
        // If we have a student, refresh its data from the database
        // This ensures that any edits made in EditStudentActivity are reflected here.
        if (currentStudent != null) {
            // We need to fetch the updated student data from the database on a background thread
            AppDatabase.databaseWriteExecutor.execute(() -> {
                // Since the ID is the primary key, we create a new method to find by ID
                // For now, let's assume you'll add getStudentById to your DAO/Repo
                // A simpler way without a new method is to pass the student back via intent result,
                // but let's stick to the reactive pattern. Let's re-fetch the list for simplicity.
                // A more direct way is needed for a single item refresh.
                // Let's assume an update requires re-fetching.
                if (mStudentViewModel.getAllStudents().getValue() != null) {
                    for (Student s : mStudentViewModel.getAllStudents().getValue()) {
                        if (s.getId().equals(currentStudent.getId())) {
                            currentStudent = s;
                            // Update UI on the main thread
                            runOnUiThread(this::updateUI);
                            break;
                        }
                    }
                }
            });
        }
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
        btnDelete = findViewById(R.id.btn_delete);
    }

    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("STUDENT_OBJECT")) {
            currentStudent = (Student) intent.getSerializableExtra("STUDENT_OBJECT");
            updateUI();
        }
    }

    private void updateUI() {
        if (currentStudent != null) {
            tvStudentName.setText(currentStudent.getUsername());
            tvStudentId.setText("ID: " + currentStudent.getId());
            tvUsername.setText(currentStudent.getUsername());
            tvEmail.setText(currentStudent.getEmail());
            tvPassword.setText(currentStudent.getPassword());
            tvGender.setText(currentStudent.getGender());
            tvPhone.setText(currentStudent.getPhone());
        }
    }

    private void setupClickableFields() {
        tvPhone.setOnClickListener(v -> {
            if (currentStudent != null && !currentStudent.getPhone().isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + currentStudent.getPhone()));
                startActivity(dialIntent);
            }
        });

        tvEmail.setOnClickListener(v -> {
            if (currentStudent != null && !currentStudent.getEmail().isEmpty()) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + currentStudent.getEmail()));
                startActivity(emailIntent);
            }
        });
    }

    private void setupButtonListeners() {
        btnBack.setOnClickListener(v -> finish());

        // *** THIS IS THE MAIN CHANGE ***
        btnEdit.setOnClickListener(v -> {
            // Open the EditStudentActivity instead of changing the phone number directly
            if (currentStudent != null) {
                Intent intent = new Intent(StudentDetailActivity.this, EditStudentActivity.class);
                // Pass the current student object to the edit screen
                intent.putExtra("STUDENT_TO_EDIT", currentStudent);
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (currentStudent != null) {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete " + currentStudent.getUsername() + "?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            mStudentViewModel.delete(currentStudent);
                            Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }
}
