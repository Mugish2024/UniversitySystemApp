package com.example.navigationproject;

// --- Add these new imports ---
import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
// --- End of new imports ---

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.navigationproject.database.AppDatabase;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.viewmodel.StudentViewModel;

public class StudentDetailActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentId, tvUsername, tvEmail, tvPassword, tvGender, tvPhone;

    private Button btnExportCsv, btnEdit, btnDelete;

    private Student currentStudent;
    private StudentViewModel mStudentViewModel;

    private static final int STORAGE_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        mStudentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        initializeViews();
        getIntentData(); // This method is now included
        setupClickableFields(); // This method is now included
        setupButtonListeners();
    }

    // onResume is optional but good for refreshing data if you expect changes from other activities
    @Override
    protected void onResume() {
        super.onResume();
        // If returning from the Edit screen, this helps refresh the data.
        if (currentStudent != null) {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                // A better approach is a findById method, but for now, we re-fetch from the list
                List<Student> students = mStudentViewModel.getAllStudents().getValue();
                if (students != null) {
                    for (Student s : students) {
                        if (s.getId().equals(currentStudent.getId())) {
                            currentStudent = s;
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

        btnExportCsv = findViewById(R.id.btn_export_csv);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
    }

    // --- MISSING METHOD 1: getIntentData ---
    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("STUDENT_OBJECT")) {
            currentStudent = (Student) intent.getSerializableExtra("STUDENT_OBJECT");
            updateUI(); // Populate the UI with the student's data
        }
    }

    // --- NEW METHOD: updateUI (to be called by getIntentData) ---
    private void updateUI() {
        if (currentStudent != null) {
            tvStudentName.setText(currentStudent.getUsername());
            tvStudentId.setText("ID: " + currentStudent.getId());
            tvUsername.setText(currentStudent.getUsername());
            tvEmail.setText(currentStudent.getEmail());
            tvGender.setText(currentStudent.getGender());
            tvPhone.setText(currentStudent.getPhone());
            // For security, always show asterisks for password
            tvPassword.setText("••••••••");
        }
    }

    // --- MISSING METHOD 2: setupClickableFields ---
    private void setupClickableFields() {
        tvEmail.setOnClickListener(v -> {
            if (currentStudent != null && !currentStudent.getEmail().isEmpty()) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + currentStudent.getEmail()));
                startActivity(Intent.createChooser(emailIntent, "Send Email"));
            }
        });

        tvPhone.setOnClickListener(v -> {
            if (currentStudent != null && !currentStudent.getPhone().isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + currentStudent.getPhone()));
                startActivity(dialIntent);
            }
        });
    }

    private void setupButtonListeners() {
        btnExportCsv.setOnClickListener(v -> checkStoragePermissionAndExport());

        btnEdit.setOnClickListener(v -> {
            if (currentStudent != null) {
                Intent intent = new Intent(StudentDetailActivity.this, EditStudentActivity.class);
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

    // --- CSV EXPORT METHODS (UNCHANGED) ---

    private void checkStoragePermissionAndExport() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            exportAllStudentsToCsv();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                exportAllStudentsToCsv();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Storage Permission Granted. Exporting...", Toast.LENGTH_SHORT).show();
                exportAllStudentsToCsv();
            } else {
                Toast.makeText(this, "Storage Permission Denied. Cannot export file.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void exportAllStudentsToCsv() {
        List<Student> students = mStudentViewModel.getAllStudents().getValue();

        if (students == null || students.isEmpty()) {
            Toast.makeText(this, "No student data available to export.", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder csvContent = new StringBuilder();
        csvContent.append("ID,Username,Email,Gender,Phone\n");

        for (Student student : students) {
            csvContent.append(student.getId()).append(",");
            csvContent.append(student.getUsername()).append(",");
            csvContent.append(student.getEmail()).append(",");
            csvContent.append(student.getGender()).append(",");
            csvContent.append(student.getPhone()).append("\n");
        }

        saveCsvFile(csvContent.toString());
    }

    private void saveCsvFile(String csvData) {
        String fileName = "students_export_" + System.currentTimeMillis() + ".csv";

        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), contentValues);

            if (uri != null) {
                try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                    outputStream.write(csvData.getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, "Successfully exported to Downloads folder", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error exporting file: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
