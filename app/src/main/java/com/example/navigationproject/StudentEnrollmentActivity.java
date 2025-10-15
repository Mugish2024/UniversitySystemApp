package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.navigationproject.model.Course;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentEnrollmentActivity extends AppCompatActivity implements CourseEnrollmentAdapter.OnCourseEnrollmentClickListener {

    private RecyclerView recyclerViewEnrolledCourses;
    private RecyclerView recyclerViewAvailableCourses;
    private TextView tvStudentName, tvEnrolledCount, tvAvailableCount;
    private Button btnBack;
    private Student currentStudent;
    private UserDataSource userDataSource;
    private List<Course> enrolledCourses;
    private List<Course> availableCourses;
    private CourseEnrollmentAdapter enrolledAdapter;
    private CourseEnrollmentAdapter availableAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_enrollment);

        // Initialize database
        userDataSource = new UserDataSource(this);

        // Initialize views
        initializeViews();

        // Get student data from intent
        getStudentData();

        // Load courses only if student data is valid
        if (currentStudent != null) {
            loadCourses();
            setupRecyclerViews();
        }

        // Setup button listeners
        setupButtonListeners();
    }

    private void initializeViews() {
        recyclerViewEnrolledCourses = findViewById(R.id.recyclerViewEnrolledCourses);
        recyclerViewAvailableCourses = findViewById(R.id.recyclerViewAvailableCourses);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvEnrolledCount = findViewById(R.id.tvEnrolledCount);
        tvAvailableCount = findViewById(R.id.tvAvailableCount);
        btnBack = findViewById(R.id.btnBack);
    }

    private void getStudentData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("STUDENT_ID")) {
            String studentId = intent.getStringExtra("STUDENT_ID");
            String username = intent.getStringExtra("STUDENT_USERNAME");
            // *** FIX: Retrieve the faculty ID from the intent ***
            int facultyId = intent.getIntExtra("STUDENT_FACULTY_ID", 0); // Use 0 as a default

            // Create the student object
            currentStudent = new Student(username, "", "", "", "");
            currentStudent.setId(studentId);
            // *** FIX: Set the faculty ID on the student object ***
            currentStudent.setFacultyId(facultyId);

            tvStudentName.setText(username + "'s Courses");
        } else {
            Toast.makeText(this, "Student data not available", Toast.LENGTH_SHORT).show();
            finish(); // Exit activity if no student data
        }
    }

    private void loadCourses() {
        // Get enrolled courses
        enrolledCourses = userDataSource.getCoursesByStudent(currentStudent.getId());

        // Get available courses (courses from student's faculty that they're not enrolled in)
        List<Course> allFacultyCourses = userDataSource.getCoursesByFaculty(currentStudent.getFacultyId());
        availableCourses = new ArrayList<>(); // Initialize to avoid null pointer

        // *** FIX: Check if allFacultyCourses is null before iterating ***
        if (allFacultyCourses != null) {
            for (Course course : allFacultyCourses) {
                if (!userDataSource.isStudentEnrolled(currentStudent.getId(), course.getId())) {
                    availableCourses.add(course);
                }
            }
        }

        updateCourseCounts();
    }

    private void setupRecyclerViews() {
        // Enrolled courses adapter
        enrolledAdapter = new CourseEnrollmentAdapter(enrolledCourses, this, true);
        recyclerViewEnrolledCourses.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewEnrolledCourses.setAdapter(enrolledAdapter);

        // Available courses adapter
        availableAdapter = new CourseEnrollmentAdapter(availableCourses, this, false);
        recyclerViewAvailableCourses.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewAvailableCourses.setAdapter(availableAdapter);
    }

    private void setupButtonListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void updateCourseCounts() {
        if (tvEnrolledCount != null && enrolledCourses != null) {
            tvEnrolledCount.setText("Enrolled: " + enrolledCourses.size() + " courses");
        }
        if (tvAvailableCount != null && availableCourses != null) {
            tvAvailableCount.setText("Available: " + availableCourses.size() + " courses");
        }
    }

    @Override
    public void onEnrollClick(Course course) {
        // Enroll student in course
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        long result = userDataSource.enrollStudentInCourse(currentStudent.getId(), course.getId(), currentDate);

        if (result != -1) {
            Toast.makeText(this, "Enrolled in " + course.getCourseName(), Toast.LENGTH_SHORT).show();
            refreshCourses();
        } else {
            Toast.makeText(this, "Failed to enroll in course", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onUnenrollClick(Course course) {
        // Unenroll student from course
        userDataSource.unenrollStudent(currentStudent.getId(), course.getId());
        Toast.makeText(this, "Unenrolled from " + course.getCourseName(), Toast.LENGTH_SHORT).show();
        refreshCourses();
    }

    @Override
    public void onUpdateGradeClick(Course course) {
        showUpdateGradeDialog(course);
    }

    private void showUpdateGradeDialog(Course course) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Grade for " + course.getCourseName());

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_update_grade, null);
        final EditText etGrade = dialogView.findViewById(R.id.etGrade);
        etGrade.setText(course.getGrade()); // Pre-fill current grade
        builder.setView(dialogView);

        builder.setPositiveButton("Update", (d, which) -> {
            String grade = etGrade.getText().toString().trim();
            if (!grade.isEmpty()) {
                int result = userDataSource.updateStudentGrade(currentStudent.getId(), course.getId(), grade);
                if (result > 0) {
                    Toast.makeText(this, "Grade updated to " + grade, Toast.LENGTH_SHORT).show();
                    refreshCourses();
                } else {
                    Toast.makeText(this, "Failed to update grade", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", (d, which) -> d.cancel());
        builder.show();
    }


    private void refreshCourses() {
        loadCourses();
        enrolledAdapter.setCourseList(enrolledCourses);
        availableAdapter.setCourseList(availableCourses);
        updateCourseCounts();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }
}
