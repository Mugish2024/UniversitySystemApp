package com.example.navigationproject.model;

import android.content.Context;
import java.util.List;

public class UserDataSource {
    private DatabaseHelper dbHelper;

    public UserDataSource(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // ========== Student Methods ==========
    public void addStudent(Student student) {
        dbHelper.addStudent(student);
    }
    public Student getStudent(String usernameOrEmail, String password) {
        return dbHelper.getStudent(usernameOrEmail, password);
    }
    public List<Student> getAllStudents() {
        return dbHelper.getAllStudents();
    }
    public Student getStudentById(String id) {
        return dbHelper.getStudentById(id);
    }
    public int updateStudent(Student student) {
        return dbHelper.updateStudent(student);
    }
    public void deleteStudent(String id) {
        dbHelper.deleteStudent(id);
    }
    public boolean checkUsername(String username) {
        return dbHelper.checkUsername(username);
    }
    public boolean checkEmail(String email) {
        return dbHelper.checkEmail(email);
    }
    public List<Student> getStudentsByFaculty(long facultyId) {
        return dbHelper.getStudentsByFaculty(facultyId);
    }


    // ========== Faculty Methods ==========
    public long addFaculty(Faculty faculty) {
        return dbHelper.addFaculty(faculty);
    }
    public Faculty getFaculty(long id) {
        return dbHelper.getFaculty(id);
    }
    public List<Faculty> getAllFaculties() {
        return dbHelper.getAllFaculties();
    }
    public int updateFaculty(Faculty faculty) {
        return dbHelper.updateFaculty(faculty);
    }
    public void deleteFaculty(long id) {
        dbHelper.deleteFaculty(id);
    }


    // ========== Course Methods (FIX: ADDED MISSING METHODS) ==========
    public long addCourse(Course course) {
        return dbHelper.addCourse(course);
    }

    public Course getCourse(long id) {
        return dbHelper.getCourse(id);
    }

    public List<Course> getAllCourses() {
        return dbHelper.getAllCourses();
    }

    public List<Course> getCoursesByFaculty(long facultyId) {
        return dbHelper.getCoursesByFaculty(facultyId);
    }

    public int updateCourse(Course course) {
        return dbHelper.updateCourse(course);
    }

    public void deleteCourse(long id) {
        dbHelper.deleteCourse(id);
    }


    // ========== General Methods ==========
    public void close() {
        dbHelper.close();
    }
}
