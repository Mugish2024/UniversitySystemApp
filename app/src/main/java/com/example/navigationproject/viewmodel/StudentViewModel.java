package com.example.navigationproject.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.navigationproject.model.Student;
import com.example.navigationproject.repository.StudentRepository;

import java.util.List;

public class StudentViewModel extends AndroidViewModel {

    private StudentRepository mRepository;
    private final LiveData<List<Student>> mAllStudents;

    public StudentViewModel(Application application) {
        super(application);
        // The ViewModel gets a reference to the Repository.
        mRepository = new StudentRepository(application);
        mAllStudents = mRepository.getAllStudents();
    }

    // --- Public API for the UI ---

    // Expose the LiveData list of students for the UI to observe.
    public LiveData<List<Student>> getAllStudents() {
        return mAllStudents;
    }

    // Wrapper for the insert method. The UI will call this.
    public void insert(Student student) {
        // The ViewModel tells the Repository to perform the insert.
        mRepository.insert(student);
    }

    // Wrapper for the update method.
    public void update(Student student) {
        mRepository.update(student);
    }

    // Wrapper for the delete method.
    public void delete(Student student) {
        mRepository.delete(student);
    }
    // ... inside the StudentViewModel class

    // Wrapper for the findByCredentials method.
    public Student findByCredentials(String usernameOrEmail, String password) {
        // The ViewModel asks the Repository to find the user.
        return mRepository.findByCredentials(usernameOrEmail, password);
    }

}
