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
import com.example.navigationproject.model.Course; // Import Course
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

    private TextView tvStudentName, tvStudentId, tvUsername, tvEmail, tvPassword, tvGender, tvPhone, tvFaculty, tvCourseCount;
    private Button btnExportCsv, btnEdit, btnDelete, btnViewEnrollments; // Added btnViewEnrollments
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
        // When returning from EditStudentActivity or other activities, refresh the details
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
        tvFaculty = findViewById(R.id.tv_faculty); // Initialize faculty TextView
        tvCourseCount = findViewById(R.id.tv_course_count); // Initialize course count TextView

        btnExportCsv = findViewById(R.id.btn_export_csv);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
        btnViewEnrollments = findViewById(R.id.btn_view_enrollments); // Initialize new button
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

    // Updated helper method to populate all UI fields from a Student object
    private void updateUI(Student student) {
        this.studentEmail = student.getEmail();
        this.studentPhone = student.getPhone();

        // Get updated enrollment count
        int courseCount = userDataSource.getEnrollmentCountByStudent(student.getId());
        student.setCourseCount(courseCount);

        // Get faculty name
        if (student.getFacultyId() > 0) {
            student.setFacultyName(userDataSource.getFaculty(student.getFacultyId()).getFacultyName());
        } else {
            student.setFacultyName("Not Assigned");
        }


        tvStudentName.setText(student.getUsername());
        tvStudentId.setText("ID: " + student.getId());
        tvUsername.setText(student.getUsername());
        tvEmail.setText(student.getEmail());
        tvPassword.setText("••••••••"); // Always hide password
        tvGender.setText(student.getGender());
        tvPhone.setText(student.getPhone());
        tvFaculty.setText(student.getFacultyName());
        tvCourseCount.setText(String.valueOf(student.getCourseCount()));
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

        // Setup listener for the new button
        btnViewEnrollments.setOnClickListener(v -> {
            navigateToEnrollments();
        });
    }

    // New method to navigate to the enrollments screen
    private void navigateToEnrollments() {
        if (currentStudent == null) {
            Toast.makeText(this, "Student data not available.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(StudentDetailActivity.this, StudentEnrollmentActivity.class);
        intent.putExtra("STUDENT_ID", studentId);
        intent.putExtra("STUDENT_USERNAME", currentStudent.getUsername());
        intent.putExtra("STUDENT_FACULTY_ID", currentStudent.getFacultyId());
        startActivity(intent);
    }


    private void showExportOptionsDialog() {
        String[] options = {"Export This Student's Details", "Export This Student's Courses", "Export All Students"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Export Data");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    exportSingleStudent();
                    break;
                case 1:
                    exportStudentCourses();
                    break;
                case 2:
                    exportAllStudents();
                    break;
            }
        });
        builder.show();
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + currentStudent.getUsername() + "? This will also unenroll them from all courses.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    userDataSource.deleteStudent(currentStudent.getId());
                    Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void exportStudentCourses() {
        if (currentStudent == null) {
            Toast.makeText(this, "Student data not available", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Course> enrolledCourses = userDataSource.getCoursesByStudent(currentStudent.getId());

        if (enrolledCourses.isEmpty()) {
            Toast.makeText(this, "Student is not enrolled in any courses.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Courses_" + currentStudent.getUsername() + "_" + timeStamp + ".csv";
            File file = createCsvFile(fileName);

            if (file != null) {
                FileWriter writer = new FileWriter(file);
                writer.append("Course Code,Course Name,Credits,Enrollment Date,Grade\n");
                for (Course course : enrolledCourses) {
                    writer.append(escapeCsvField(course.getCourseCode())).append(",");
                    writer.append(escapeCsvField(course.getCourseName())).append(",");
                    writer.append(String.valueOf(course.getCredits())).append(",");
                    writer.append(escapeCsvField(course.getEnrollmentDate())).append(",");
                    writer.append(escapeCsvField(course.getGrade())).append("\n");
                }
                writer.flush();
                writer.close();
                shareCsvFile(file, "Export Courses for " + currentStudent.getUsername());
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error exporting course data", Toast.LENGTH_SHORT).show();
        }
    }


    private void exportSingleStudent() {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Student_" + currentStudent.getUsername() + "_" + timeStamp + ".csv";
            File file = createCsvFile(fileName);

            if (file != null) {
                FileWriter writer = new FileWriter(file);
                writer.append("ID,Username,Email,Gender,Phone,Faculty,Courses Enrolled\n");
                writer.append(currentStudent.getId()).append(",");
                writer.append(escapeCsvField(currentStudent.getUsername())).append(",");
                writer.append(escapeCsvField(currentStudent.getEmail())).append(",");
                writer.append(escapeCsvField(currentStudent.getGender())).append(",");
                writer.append(escapeCsvField(currentStudent.getPhone())).append(",");
                writer.append(escapeCsvField(currentStudent.getFacultyName())).append(",");
                writer.append(String.valueOf(currentStudent.getCourseCount())).append("\n");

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
                writer.append("ID,Username,Email,Gender,Phone,Faculty,Courses Enrolled\n");
                for (Student student : allStudents) {
                    writer.append(student.getId()).append(",");
                    writer.append(escapeCsvField(student.getUsername())).append(",");
                    writer.append(escapeCsvField(student.getEmail())).append(",");
                    writer.append(escapeCsvField(student.getGender())).append(",");
                    writer.append(escapeCsvField(student.getPhone())).append(",");
                    writer.append(escapeCsvField(student.getFacultyName())).append(",");
                    writer.append(String.valueOf(student.getCourseCount())).append("\n");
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
            // userDataSource.close(); // Closing the datasource is handled by the framework
        }
    }
}
