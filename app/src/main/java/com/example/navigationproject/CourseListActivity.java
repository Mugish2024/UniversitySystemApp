package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
// This import is no longer needed
// import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Import FloatingActionButton
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.navigationproject.model.Course;
import com.example.navigationproject.model.Faculty;
import com.example.navigationproject.model.UserDataSource;
import java.util.ArrayList;
import java.util.List;

public class CourseListActivity extends AppCompatActivity {

    private ListView listViewCourses;
    // FIX 1: Change Button to FloatingActionButton and remove btnBack
    private FloatingActionButton btnAddCourse;
    private Spinner spinnerFacultyFilter;
    private List<Course> courseList;
    private List<Faculty> facultyList;
    private UserDataSource userDataSource;
    private long selectedFacultyId = -1; // -1 means all faculties

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        // Initialize database
        userDataSource = new UserDataSource(this);

        // Initialize views
        initializeViews();

        // Load faculties for spinner
        loadFaculties();

        // Setup button listeners
        setupButtonListeners();

        // Setup list item click listener
        setupListItemClickListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the course list when returning to the activity
        loadCourses();
    }

    private void initializeViews() {
        listViewCourses = findViewById(R.id.listViewCourses);
        // This cast is now correct
        btnAddCourse = findViewById(R.id.btnAddCourse);
        // FIX 2: Remove the line for the non-existent btnBack
        // btnBack = findViewById(R.id.btnBack);
        spinnerFacultyFilter = findViewById(R.id.spinnerFacultyFilter);
    }

    private void loadFaculties() {
        facultyList = userDataSource.getAllFaculties();

        // Create adapter for faculty spinner
        List<String> facultyNames = new ArrayList<>();
        facultyNames.add("All Faculties");

        for (Faculty faculty : facultyList) {
            facultyNames.add(faculty.getFacultyName());
        }

        ArrayAdapter<String> facultyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                facultyNames
        );
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFacultyFilter.setAdapter(facultyAdapter);

        // Set spinner listener
        spinnerFacultyFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    selectedFacultyId = -1; // All faculties
                } else {
                    selectedFacultyId = facultyList.get(position - 1).getId();
                }
                loadCourses(); // Reload courses based on filter
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedFacultyId = -1;
            }
        });

        // Check if we came from a specific faculty
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("FACULTY_ID")) {
            long facultyId = intent.getLongExtra("FACULTY_ID", -1);
            String facultyName = intent.getStringExtra("FACULTY_NAME");

            if (facultyId != -1) {
                // Find the faculty in the list and select it
                for (int i = 0; i < facultyList.size(); i++) {
                    if (facultyList.get(i).getId() == facultyId) {
                        spinnerFacultyFilter.setSelection(i + 1); // +1 because of "All Faculties"
                        break;
                    }
                }

                if (facultyName != null) {
                    setTitle("Courses - " + facultyName);
                }
            }
        }
    }

    private void loadCourses() {
        if (selectedFacultyId == -1) {
            courseList = userDataSource.getAllCourses(); // This already gets enrollment counts
        } else {
            courseList = userDataSource.getCoursesByFaculty(selectedFacultyId); // Faculty-specific courses
        }

        if (courseList == null || courseList.isEmpty()) {
            // Show empty state
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    new String[]{"No courses found. Add your first course!"}
            );
            listViewCourses.setAdapter(adapter);
        } else {
            // Create display list with course details including enrollment count
            String[] displayList = new String[courseList.size()];
            for (int i = 0; i < courseList.size(); i++) {
                Course course = courseList.get(i);

                // If not filtering by faculty, the faculty name is already in the course object
                String facultyInfo = (selectedFacultyId != -1 && course.getFacultyName() != null) ?
                        " - " + course.getFacultyName() : "";

                // Display enrollment count
                String enrollmentInfo = course.getEnrollmentCount() + " enrolled";

                displayList[i] = course.getCourseCode() + ": " + course.getCourseName() +
                        "\n" + enrollmentInfo + " | " + course.getCredits() + " credits" + facultyInfo;
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    displayList
            );
            listViewCourses.setAdapter(adapter);
        }
    }

    private void updateCourseItemWithEnrollmentInfo(Course course) {
        // Get enrollment count for this course
        int enrollmentCount = userDataSource.getEnrollmentCountByCourse(course.getId());
        course.setEnrollmentCount(enrollmentCount);

        // You can display this info in your course list item
        // For example, in your adapter, show: "15 students enrolled"
    }


    private void setupButtonListeners() {
        btnAddCourse.setOnClickListener(v -> {
            showAddCourseDialog();
        });

        // FIX 3: Remove the listener for the non-existent btnBack
        /*
        btnBack.setOnClickListener(v -> {
            finish();
        });
        */
    }

    private void setupListItemClickListener() {
        listViewCourses.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (courseList != null && !courseList.isEmpty()) {
                    Course selectedCourse = courseList.get(position);
                    showCourseOptionsDialog(selectedCourse);
                }
            }
        });
    }

    private void showAddCourseDialog() {
        if (facultyList.isEmpty()) {
            Toast.makeText(this, "Please create a faculty first", Toast.LENGTH_SHORT).show();
            return;
        }

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add New Course");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_course, null);
        builder.setView(dialogView);

        // Get references to views
        android.widget.EditText etCourseName = dialogView.findViewById(R.id.etCourseName);
        android.widget.EditText etCourseCode = dialogView.findViewById(R.id.etCourseCode);
        android.widget.EditText etCredits = dialogView.findViewById(R.id.etCredits);
        Spinner spinnerFaculty = dialogView.findViewById(R.id.spinnerFaculty);

        // Setup faculty spinner
        ArrayAdapter<Faculty> facultyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                facultyList
        );
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(facultyAdapter);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String courseName = etCourseName.getText().toString().trim();
            String courseCode = etCourseCode.getText().toString().trim();
            String creditsStr = etCredits.getText().toString().trim();
            Faculty selectedFaculty = (Faculty) spinnerFaculty.getSelectedItem();

            if (courseName.isEmpty() || courseCode.isEmpty() || creditsStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int credits = Integer.parseInt(creditsStr);
                Course newCourse = new Course(courseName, courseCode, credits, selectedFaculty.getId());
                long courseId = userDataSource.addCourse(newCourse);

                if (courseId != -1) {
                    Toast.makeText(this, "Course added successfully", Toast.LENGTH_SHORT).show();
                    loadCourses(); // Refresh the list
                } else {
                    Toast.makeText(this, "Failed to add course", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter valid credits", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showCourseOptionsDialog(Course course) {
        String[] options = {"View Students", "Edit Course", "Delete Course"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(course.getCourseName());
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    // View Students in this course
                    Intent intent = new Intent(CourseListActivity.this, CourseEnrollmentAdapter.class);
                    intent.putExtra("COURSE_ID", course.getId());
                    intent.putExtra("COURSE_NAME", course.getCourseName());
                    startActivity(intent);
                    break;
                case 1:
                    // Edit Course
                    showEditCourseDialog(course);
                    break;
                case 2:
                    // Delete Course
                    showDeleteCourseDialog(course);
                    break;
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditCourseDialog(Course course) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Edit Course");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_course, null);
        builder.setView(dialogView);

        // Get references to views
        android.widget.EditText etCourseName = dialogView.findViewById(R.id.etCourseName);
        android.widget.EditText etCourseCode = dialogView.findViewById(R.id.etCourseCode);
        android.widget.EditText etCredits = dialogView.findViewById(R.id.etCredits);
        Spinner spinnerFaculty = dialogView.findViewById(R.id.spinnerFaculty);

        // Setup faculty spinner
        ArrayAdapter<Faculty> facultyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                facultyList
        );
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(facultyAdapter);

        // Set current values
        etCourseName.setText(course.getCourseName());
        etCourseCode.setText(course.getCourseCode());
        etCredits.setText(String.valueOf(course.getCredits()));

        // Select current faculty
        for (int i = 0; i < facultyList.size(); i++) {
            if (facultyList.get(i).getId() == course.getFacultyId()) {
                spinnerFaculty.setSelection(i);
                break;
            }
        }

        builder.setPositiveButton("Update", (dialog, which) -> {
            String courseName = etCourseName.getText().toString().trim();
            String courseCode = etCourseCode.getText().toString().trim();
            String creditsStr = etCredits.getText().toString().trim();
            Faculty selectedFaculty = (Faculty) spinnerFaculty.getSelectedItem();

            if (courseName.isEmpty() || courseCode.isEmpty() || creditsStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update course object
            course.setCourseName(courseName);
            course.setCourseCode(courseCode);
            course.setCredits(Integer.parseInt(creditsStr));
            course.setFacultyId(selectedFaculty.getId());

            int rowsAffected = userDataSource.updateCourse(course);
            if (rowsAffected > 0) {
                Toast.makeText(this, "Course updated successfully", Toast.LENGTH_SHORT).show();
                loadCourses(); // Refresh the list
            } else {
                Toast.makeText(this, "Failed to update course", Toast.LENGTH_SHORT).show();
            }

        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteCourseDialog(Course course) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Course")
                .setMessage("Are you sure you want to delete '" + course.getCourseName() + "'? This will also unenroll all students from this course.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    userDataSource.deleteCourse(course.getId());
                    Toast.makeText(this, "Course deleted successfully", Toast.LENGTH_SHORT).show();
                    loadCourses(); // Refresh the list
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
