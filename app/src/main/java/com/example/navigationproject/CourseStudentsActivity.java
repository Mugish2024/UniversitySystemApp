package com.example.navigationproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.navigationproject.model.Student;
import com.example.navigationproject.model.UserDataSource;
import java.util.List;

public class CourseStudentsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvCourseTitle;
    private UserDataSource userDataSource;
    private long courseId;
    private StudentAdapter adapter; // Use your existing StudentAdapter

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_students);

        userDataSource = new UserDataSource(this);
        recyclerView = findViewById(R.id.rv_students_in_course);
        tvCourseTitle = findViewById(R.id.tv_course_title);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("COURSE_ID")) {
            courseId = intent.getLongExtra("COURSE_ID", -1);
            String courseName = intent.getStringExtra("COURSE_NAME");

            if (courseName != null) {
                tvCourseTitle.setText("Students in " + courseName);
            }

            if (courseId != -1) {
                loadStudents();
            }
        } else {
            Toast.makeText(this, "Course data not found.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadStudents() {
        List<Student> studentList = userDataSource.getStudentsByCourse(courseId);

        if (studentList == null || studentList.isEmpty()) {
            Toast.makeText(this, "No students are enrolled in this course.", Toast.LENGTH_SHORT).show();
        }

        // *** FIX: Use your existing StudentAdapter and its click listener ***
        adapter = new StudentAdapter(studentList, new StudentAdapter.OnStudentClickListener() {
            @Override
            public void onStudentClick(Student student) {
                // Navigate to the student detail screen
                Intent detailIntent = new Intent(CourseStudentsActivity.this, StudentDetailActivity.class);
                detailIntent.putExtra("STUDENT_ID", student.getId());
                startActivity(detailIntent);
            }

            @Override
            public void onStudentLongClick(Student student, View view) {
                // You can add functionality for long-clicking here if needed, like showing a context menu.
                Toast.makeText(CourseStudentsActivity.this, "Long-clicked " + student.getUsername(), Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDataSource != null) {
            userDataSource.close();
        }
    }
}
