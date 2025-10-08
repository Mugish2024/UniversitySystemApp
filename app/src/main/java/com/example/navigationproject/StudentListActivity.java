package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider; // 1. Import ViewModel components

import com.example.navigationproject.model.Student;
// import com.example.navigationproject.model.UserDataSource; // 2. Remove old data source
import com.example.navigationproject.viewmodel.StudentViewModel; // 3. Import the ViewModel

import java.util.ArrayList;
import java.util.List;

public class StudentListActivity extends AppCompatActivity {

    private ListView listViewStudents;
    private List<Student> studentList = new ArrayList<>(); // Initialize as empty list
    private ArrayAdapter<String> adapter;
    private ArrayList<String> displayList = new ArrayList<>();

    private StudentViewModel mStudentViewModel; // 4. Declare the ViewModel

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        listViewStudents = findViewById(R.id.listViewStudents);

        // 5. Initialize the ViewModel
        mStudentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        // 6. Setup the adapter once
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewStudents.setAdapter(adapter);

        // 7. Observe the LiveData from the ViewModel
        mStudentViewModel.getAllStudents().observe(this, students -> {
            // This block will be executed automatically whenever the data in the database changes.
            this.studentList.clear();
            this.studentList.addAll(students);
            updateDisplayList();
        });

        // 8. Setup click listener
        setupItemClickListener();
    }

    private void updateDisplayList() {
        displayList.clear();
        for (Student student : studentList) {
            displayList.add("Name: " + student.getUsername() + " (ID: " + student.getId() + ")");
        }
        // Notify the adapter that the underlying data has changed
        adapter.notifyDataSetChanged();
    }

    private void setupItemClickListener() {
        listViewStudents.setOnItemClickListener((parent, view, position, id) -> {
            // Get the selected student from our local list
            Student selectedStudent = studentList.get(position);

            // Create intent to open StudentDetailActivity
            Intent intent = new Intent(StudentListActivity.this, StudentDetailActivity.class);

            // 9. Pass the entire Student object since it's Serializable
            intent.putExtra("STUDENT_OBJECT", selectedStudent);

            // Start the activity
            startActivity(intent);
        });
    }
}
