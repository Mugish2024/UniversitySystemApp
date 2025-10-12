package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.navigationproject.model.Faculty;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;
import java.util.ArrayList;
import java.util.List;

public class StudentListActivity extends AppCompatActivity implements StudentAdapter.OnStudentClickListener {

    private RecyclerView recyclerViewStudents;
    private Spinner spinnerFacultyFilter;
    private TextView tvStudentCount, tvActivityTitle;
    private LinearLayout emptyState;
    private StudentAdapter studentAdapter;
    private List<Student> studentList;
    private List<Faculty> facultyList;
    private UserDataSource userDataSource;
    private long selectedFacultyId = -1; // -1 means all faculties

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        // Initialize database
        userDataSource = new UserDataSource(this);

        // Initialize views
        initializeViews();

        // Load faculties for spinner
        loadFaculties();

        // Load students
        loadStudents();

        // Setup RecyclerView
        setupRecyclerView();

        // Check if we came from a specific faculty
        checkIntentExtras();
    }

    private void initializeViews() {
        recyclerViewStudents = findViewById(R.id.recyclerViewStudents);
        spinnerFacultyFilter = findViewById(R.id.spinnerFacultyFilter);
        tvStudentCount = findViewById(R.id.tv_student_count);
        tvActivityTitle = findViewById(R.id.tv_activity_title);
        emptyState = findViewById(R.id.empty_state);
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
        spinnerFacultyFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    selectedFacultyId = -1; // All faculties
                } else {
                    selectedFacultyId = facultyList.get(position - 1).getId();
                }
                loadStudents(); // Reload students based on filter
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedFacultyId = -1;
            }
        });
    }

    private void loadStudents() {
        if (selectedFacultyId == -1) {
            studentList = userDataSource.getAllStudents(); // All students
        } else {
            studentList = userDataSource.getStudentsByFaculty(selectedFacultyId); // Faculty-specific students
        }

        updateStudentCount();
        updateEmptyState();

        if (studentAdapter != null) {
            studentAdapter.setStudentList(studentList);
        }
    }

    private void setupRecyclerView() {
        studentAdapter = new StudentAdapter(studentList, this);
        recyclerViewStudents.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewStudents.setAdapter(studentAdapter);
    }

    private void checkIntentExtras() {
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
                    tvActivityTitle.setText("Students - " + facultyName);
                }
            }
        }
    }

    private void updateStudentCount() {
        if (tvStudentCount != null) {
            String countText = studentList.size() + " Student" + (studentList.size() != 1 ? "s" : "") + " Found";
            tvStudentCount.setText(countText);
        }
    }

    private void updateEmptyState() {
        if (emptyState != null) {
            if (studentList.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                recyclerViewStudents.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                recyclerViewStudents.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onStudentClick(Student student) {
        // Create intent to open StudentDetailActivity
        Intent intent = new Intent(StudentListActivity.this, StudentDetailActivity.class);

        // Pass the selected student's details
        intent.putExtra("STUDENT_ID", student.getId());
        intent.putExtra("STUDENT_USERNAME", student.getUsername());
        intent.putExtra("STUDENT_PASSWORD", student.getPassword());
        intent.putExtra("STUDENT_GENDER", student.getGender());
        intent.putExtra("STUDENT_EMAIL", student.getEmail());
        intent.putExtra("STUDENT_PHONE", student.getPhone());
        intent.putExtra("STUDENT_FACULTY_ID", student.getFacultyId());

        // Start the activity
        startActivity(intent);
    }

    @Override
    public void onStudentLongClick(Student student, View view) {
        // Optional: Implement long click for additional actions
        // For example, show a context menu with quick actions
        showStudentContextMenu(student, view);
    }

    private void showStudentContextMenu(Student student, View view) {
        android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(this, view);
        popupMenu.getMenu().add("View Faculty");
        popupMenu.getMenu().add("Send Email");
        popupMenu.getMenu().add("Call Student");

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("View Faculty")) {
                viewFacultyDetails(student.getFacultyId());
                return true;
            } else if (item.getTitle().equals("Send Email")) {
                sendEmailToStudent(student);
                return true;
            } else if (item.getTitle().equals("Call Student")) {
                callStudent(student);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void viewFacultyDetails(long facultyId) {
        Faculty faculty = userDataSource.getFaculty(facultyId);
        if (faculty != null) {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Faculty Information");
            builder.setMessage("Faculty: " + faculty.getFacultyName() + "\nDean: " + faculty.getDeanName());
            builder.setPositiveButton("OK", null);
            builder.show();
        } else {
            Toast.makeText(this, "Faculty information not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendEmailToStudent(Student student) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(android.net.Uri.parse("mailto:" + student.getEmail()));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Message from Student App");

        if (emailIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(emailIntent);
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void callStudent(Student student) {
        Intent dialIntent = new Intent(Intent.ACTION_DIAL);
        dialIntent.setData(android.net.Uri.parse("tel:" + student.getPhone()));

        if (dialIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(dialIntent);
        } else {
            Toast.makeText(this, "No dialer app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }
}