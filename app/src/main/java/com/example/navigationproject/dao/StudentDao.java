package com.example.navigationproject.dao;

import androidx.lifecycle.LiveData;import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.navigationproject.model.Student;

import java.util.List;

// 1. @Dao annotation identifies this as a DAO interface for Room.
@Dao
public interface StudentDao {

    // 2. Insert a student. onConflict replaces the student if the ID already exists.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Student student);

    // 3. Update an existing student.
    @Update
    void update(Student student);

    // 4. Delete a student.
    // @Query("DELETE FROM student_table WHERE id = :studentId")
    // void deleteById(String studentId);

    // An easier way to delete is by passing the student object
    @androidx.room.Delete
    void delete(Student student);

    // 5. Get all students from the table, ordered by username.
    //    LiveData makes the UI update automatically when the data changes.
    @Query("SELECT * FROM student_table ORDER BY username ASC")
    LiveData<List<Student>> getAllStudents();

    // 6. Get a single student by their ID.
    @Query("SELECT * FROM student_table WHERE id = :studentId")
    LiveData<Student> getStudentById(String studentId);

    // 7. Delete all students from the table.
    @Query("DELETE FROM student_table")
    void deleteAll();
    // ... inside the StudentDao interface

    // New method for login verification
    @Query("SELECT * FROM student_table WHERE (username = :usernameOrEmail OR email = :usernameOrEmail) AND password = :password LIMIT 1")
    Student findByCredentials(String usernameOrEmail, String password);

}
