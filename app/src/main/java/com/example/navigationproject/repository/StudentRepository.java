package com.example.navigationproject.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.example.navigationproject.dao.StudentDao;
import com.example.navigationproject.database.AppDatabase;
import com.example.navigationproject.model.Student;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

// This is the class where you will operate the database connection.
public class StudentRepository {

    private StudentDao mStudentDao;
    private LiveData<List<Student>> mAllStudents;

    // Constructor to get a handle to the database and the DAO.
    public StudentRepository(Application application) {
        // 1. Get the database instance.
        AppDatabase db = AppDatabase.getDatabase(application);
        // 2. Get the DAO from the database instance.
        mStudentDao = db.studentDao();
        // 3. Get the list of all students from the DAO.
        mAllStudents = mStudentDao.getAllStudents();
    }

    // --- Public API for the rest of the app ---

    // Method to get all students. Room executes this on a background thread.
    public LiveData<List<Student>> getAllStudents() {
        return mAllStudents;
    }

    // Method to insert a student. Must be called on a non-UI thread.
    public void insert(Student student) {
        // Use the ExecutorService from AppDatabase to run this in the background.
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mStudentDao.insert(student);
        });
    }

    // Method to update a student.
    public void update(Student student) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mStudentDao.update(student);
        });
    }

    // Method to delete a student.
    public void delete(Student student) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mStudentDao.delete(student);
        });
    }

    // Method to find a user by credentials for the login process.
    public Student findByCredentials(String usernameOrEmail, String password) {
        // We need to get a result back from the background thread.
        // Using a Callable is a good way to do this.
        Callable<Student> callable = () -> mStudentDao.findByCredentials(usernameOrEmail, password);

        // Submit the task to the executor service.
        Future<Student> future = AppDatabase.databaseWriteExecutor.submit(callable);

        try {
            // future.get() blocks the current thread until the result is available.
            // That's why we must call this repository method from a background thread in the LoginActivity.
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            // Log the error and return null if something goes wrong.
            e.printStackTrace();
            return null;
        }
    }
}
