package com.example.navigationproject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentDetailActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentId, tvUsername, tvEmail, tvPassword, tvGender, tvPhone;
    private Button btnExportCsv, btnEdit, btnDelete;
    private UserDataSource userDataSource;
    private String studentId, studentEmail, studentPhone;
    private Student currentStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        userDataSource = new UserDataSource(this);
        initializeViews();
        getIntentData();
        setupClickableFields();
        setupButtonListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // When returning from EditStudentActivity, refresh the details
        if (studentId != null) {
            currentStudent = userDataSource.getStudentById(studentId);
            if (currentStudent != null) {
                // Update the UI with potentially new data
                updateUI(currentStudent);
            }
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

    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("STUDENT_ID")) {
            studentId = intent.getStringExtra("STUDENT_ID");
            // Load the full student object from the database using the ID
            currentStudent = userDataSource.getStudentById(studentId);
            if (currentStudent != null) {
                updateUI(currentStudent);
            }
        }
    }

    // New helper method to populate all UI fields from a Student object
    private void updateUI(Student student) {
        this.studentEmail = student.getEmail();
        this.studentPhone = student.getPhone();

        tvStudentName.setText(student.getUsername());
        tvStudentId.setText("ID: " + student.getId());
        tvUsername.setText(student.getUsername());
        tvEmail.setText(student.getEmail());
        tvPassword.setText("••••••••"); // Always hide password
        tvGender.setText(student.getGender());
        tvPhone.setText(student.getPhone());
    }

    private void setupClickableFields() {
        // Make Phone clickable - Launch dialer
        tvPhone.setOnClickListener(v -> {
            if (studentPhone != null && !studentPhone.isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + studentPhone));
                startActivity(dialIntent);
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Make Email clickable - Launch email app
        tvEmail.setOnClickListener(v -> {
            if (studentEmail != null && !studentEmail.isEmpty()) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + studentEmail));
                startActivity(emailIntent);
            } else {
                Toast.makeText(this, "Email not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupButtonListeners() {
        btnExportCsv.setOnClickListener(v -> showExportOptionsDialog());

        // *** FIX: This now correctly launches the EditStudentActivity ***
        btnEdit.setOnClickListener(v -> {
            if (currentStudent != null) {
                Intent intent = new Intent(StudentDetailActivity.this, EditStudentActivity.class);
                intent.putExtra("STUDENT_TO_EDIT", currentStudent);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Cannot edit student, data not found.", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    // The showEditDialog() method has been removed to avoid conflicts.

    private void showExportOptionsDialog() {
        // ... (This method and other export/delete methods remain unchanged)
        String[] options = {"Export This Student", "Export All Students"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Export Student Data");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                exportSingleStudent();
            } else {
                exportAllStudents();
            }
        });
        builder.show();
    }

    private void showDeleteConfirmationDialog() {
        // ... (This method remains unchanged)
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + currentStudent.getUsername() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    userDataSource.deleteStudent(currentStudent.getId());
                    Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // All other methods (exportSingleStudent, exportAllStudents, etc.) remain here...
    private void exportSingleStudent() {
        // ... (code is unchanged)
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Student_" + currentStudent.getUsername() + "_" + timeStamp + ".csv";
            File file = createCsvFile(fileName);

            if (file != null) {
                FileWriter writer = new FileWriter(file);
                writer.append("ID,Username,Email,Gender,Phone\n");
                writer.append(currentStudent.getId()).append(",");
                writer.append(escapeCsvField(currentStudent.getUsername())).append(",");
                writer.append(escapeCsvField(currentStudent.getEmail())).append(",");
                writer.append(escapeCsvField(currentStudent.getGender())).append(",");
                writer.append(escapeCsvField(currentStudent.getPhone())).append("\n");
                writer.flush();
                writer.close();
                shareCsvFile(file, "Export Student: " + currentStudent.getUsername());
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error exporting student data", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportAllStudents() {
        // ... (code is unchanged)
        try {
            List<Student> allStudents = userDataSource.getAllStudents();
            if (allStudents.isEmpty()) {
                Toast.makeText(this, "No students to export", Toast.LENGTH_SHORT).show();
                return;
            }
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "All_Students_" + timeStamp + ".csv";
            File file = createCsvFile(fileName);

            if (file != null) {
                FileWriter writer = new FileWriter(file);
                writer.append("ID,Username,Email,Gender,Phone\n");
                for (Student student : allStudents) {
                    writer.append(student.getId()).append(",");
                    writer.append(escapeCsvField(student.getUsername())).append(",");
                    writer.append(escapeCsvField(student.getEmail())).append(",");
                    writer.append(escapeCsvField(student.getGender())).append(",");
                    writer.append(escapeCsvField(student.getPhone())).append("\n");
                }
                writer.flush();
                writer.close();
                shareCsvFile(file, "Export All Students");
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error exporting students data", Toast.LENGTH_SHORT).show();
        }
    }

    private File createCsvFile(String fileName) throws IOException {
        // ... (code is unchanged)
        File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        File file = new File(directory, fileName);
        if (!file.exists()) {
            file.createNewFile();
        }
        return file;
    }

    private void shareCsvFile(File file, String subject) {
        // ... (code is unchanged)
        try {
            Uri contentUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share CSV File"));
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error sharing file", Toast.LENGTH_SHORT).show();
        }
    }

    private String escapeCsvField(String field) {
        // ... (code is unchanged)
        if (field == null) {
            return "";
        }
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }
}
