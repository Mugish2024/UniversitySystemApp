package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
// import android.widget.Button; // No longer needed
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// *** ADD THIS IMPORT ***
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.navigationproject.model.Faculty;
import com.example.navigationproject.model.UserDataSource;
import java.util.List;

public class FacultyListActivity extends AppCompatActivity {

    private ListView listViewFaculties;
    // --- FIX 1: Update variable types and remove obsolete ones ---
    private FloatingActionButton btnAddFaculty;
    // private Button btnViewCourses, btnBack; // These are removed

    private List<Faculty> facultyList;
    private UserDataSource userDataSource;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty_list);

        // Initialize database
        userDataSource = new UserDataSource(this);

        // Initialize views
        initializeViews();

        // Load faculties
        loadFaculties();

        // Setup button listeners
        setupButtonListeners();

        // Setup list item click listener
        setupListItemClickListener();
    }

    private void initializeViews() {
        listViewFaculties = findViewById(R.id.listViewFaculties);
        // This is now correct
        btnAddFaculty = findViewById(R.id.btnAddFaculty);

        // --- FIX 2: Remove lines for non-existent buttons ---
        // btnViewCourses = findViewById(R.id.btnViewCourses);
        // btnBack = findViewById(R.id.btnBack);
    }

    private void loadFaculties() {
        facultyList = userDataSource.getAllFaculties();

        if (facultyList.isEmpty()) {
            // Show empty state
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    new String[]{"No faculties found. Add your first faculty!"}
            );
            listViewFaculties.setAdapter(adapter);
        } else {
            // Create display list with faculty details
            String[] displayList = new String[facultyList.size()];
            for (int i = 0; i < facultyList.size(); i++) {
                Faculty faculty = facultyList.get(i);
                displayList[i] = faculty.getFacultyName() + "\nDean: " + faculty.getDeanName();
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    displayList
            );
            listViewFaculties.setAdapter(adapter);
        }
    }

    private void setupButtonListeners() {
        btnAddFaculty.setOnClickListener(v -> {
            showAddFacultyDialog();
        });

        // --- FIX 3: Remove listeners for non-existent buttons ---
        /*
        btnViewCourses.setOnClickListener(v -> {
            // Navigate to CourseListActivity
            Intent intent = new Intent(FacultyListActivity.this, CourseListActivity.class);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> {
            finish();
        });
        */
    }

    // The rest of your methods (setupListItemClickListener, showAddFacultyDialog, etc.) are correct and do not need changes.
    // I am including them here for completeness.

    private void setupListItemClickListener() {
        listViewFaculties.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (!facultyList.isEmpty()) {
                    Faculty selectedFaculty = facultyList.get(position);
                    showFacultyOptionsDialog(selectedFaculty);
                }
            }
        });
    }

    private void showAddFacultyDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add New Faculty");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_faculty, null);
        builder.setView(dialogView);

        // Get references to edit texts
        android.widget.EditText etFacultyName = dialogView.findViewById(R.id.etFacultyName);
        android.widget.EditText etDeanName = dialogView.findViewById(R.id.etDeanName);

        builder.setPositiveButton("Add", (d, which) -> {
            String facultyName = etFacultyName.getText().toString().trim();
            String deanName = etDeanName.getText().toString().trim();

            if (facultyName.isEmpty() || deanName.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Faculty newFaculty = new Faculty(facultyName, deanName);
            long facultyId = userDataSource.addFaculty(newFaculty);

            if (facultyId != -1) {
                Toast.makeText(this, "Faculty added successfully", Toast.LENGTH_SHORT).show();
                loadFaculties(); // Refresh the list
            } else {
                Toast.makeText(this, "Failed to add faculty, name might already exist.", Toast.LENGTH_LONG).show();
            }
        });

        builder.setNegativeButton("Cancel", (d, which) -> d.cancel());
        builder.show();
    }

    private void showFacultyOptionsDialog(Faculty faculty) {
        String[] options = {"View Students", "View Courses", "Edit Faculty", "Delete Faculty"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(faculty.getFacultyName());
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    // View Students in this faculty
                    viewStudentsInFaculty(faculty);
                    break;
                case 1:
                    // View Courses in this faculty
                    viewCoursesInFaculty(faculty);
                    break;
                case 2:
                    // Edit Faculty
                    showEditFacultyDialog(faculty);
                    break;
                case 3:
                    // Delete Faculty
                    showDeleteFacultyDialog(faculty);
                    break;
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void viewStudentsInFaculty(Faculty faculty) {
        Intent intent = new Intent(FacultyListActivity.this, StudentListActivity.class);
        intent.putExtra("FACULTY_ID", faculty.getId());
        intent.putExtra("FACULTY_NAME", faculty.getFacultyName());
        startActivity(intent);
    }

    private void viewCoursesInFaculty(Faculty faculty) {
        Intent intent = new Intent(FacultyListActivity.this, CourseListActivity.class);
        intent.putExtra("FACULTY_ID", faculty.getId());
        intent.putExtra("FACULTY_NAME", faculty.getFacultyName());
        startActivity(intent);
    }

    private void showEditFacultyDialog(Faculty faculty) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Edit Faculty");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_faculty, null);
        builder.setView(dialogView);

        // Get references to edit texts
        android.widget.EditText etFacultyName = dialogView.findViewById(R.id.etFacultyName);
        android.widget.EditText etDeanName = dialogView.findViewById(R.id.etDeanName);

        // Set current values
        etFacultyName.setText(faculty.getFacultyName());
        etDeanName.setText(faculty.getDeanName());

        builder.setPositiveButton("Update", (dialog, which) -> {
            String facultyName = etFacultyName.getText().toString().trim();
            String deanName = etDeanName.getText().toString().trim();

            if (facultyName.isEmpty() || deanName.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            faculty.setFacultyName(facultyName);
            faculty.setDeanName(deanName);

            int result = userDataSource.updateFaculty(faculty);
            if (result > 0) {
                Toast.makeText(this, "Faculty updated successfully", Toast.LENGTH_SHORT).show();
                loadFaculties(); // Refresh the list
            } else {
                Toast.makeText(this, "Failed to update faculty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showDeleteFacultyDialog(Faculty faculty) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Delete Faculty");
        builder.setMessage("Are you sure you want to delete " + faculty.getFacultyName() + "? This will also delete all associated courses.");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            userDataSource.deleteFaculty(faculty.getId());
            Toast.makeText(this, "Faculty deleted successfully", Toast.LENGTH_SHORT).show();
            loadFaculties(); // Refresh the list
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        // Make the delete button red for emphasis
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(android.R.color.holo_red_dark));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }
}
