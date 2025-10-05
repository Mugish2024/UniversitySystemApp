package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.AdapterView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;
import java.util.ArrayList;

public class StudentListActivity extends AppCompatActivity {

    private ListView listViewStudents;
    private ArrayList<Student> studentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        listViewStudents = findViewById(R.id.listViewStudents);
        studentList = UserDataSource.registeredUsers;

        displayStudents();
        setupItemClickListener();
    }

    private void displayStudents() {
        ArrayList<String> displayList = new ArrayList<>();
        for (Student student : studentList) {
            displayList.add("ID: " + student.getId() + " - Name: " + student.getUsername());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        listViewStudents.setAdapter(adapter);
    }

    private void setupItemClickListener() {
        listViewStudents.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, android.view.View view, int position, long id) {
                // Get the selected student
                Student selectedStudent = studentList.get(position);

                // Create intent to open StudentDetailActivity
                Intent intent = new Intent(StudentListActivity.this, StudentDetailActivity.class);

                // Pass the selected student's details
                intent.putExtra("STUDENT_ID", selectedStudent.getId());
                intent.putExtra("STUDENT_USERNAME", selectedStudent.getUsername());
                intent.putExtra("STUDENT_PASSWORD", selectedStudent.getPassword());
                intent.putExtra("STUDENT_GENDER", selectedStudent.getGender());
                intent.putExtra("STUDENT_EMAIL", selectedStudent.getEmail());
                intent.putExtra("STUDENT_PHONE", selectedStudent.getPhone());

                // Start the activity
                startActivity(intent);
            }
        });
    }
}