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
        // This method is missing in the provided DatabaseHelper, you might need to add it.
        // For now, I'll assume it exists or will be added.
        // return dbHelper.checkUsername(username);
        return false; // Placeholder
    }
    public boolean checkEmail(String email) {
        // This method is also missing in the provided DatabaseHelper.
        // return dbHelper.checkEmail(email);
        return false; // Placeholder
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


    // ========== Course Methods ==========
    public long addCourse(Course course) {
        // This method is missing in the provided DatabaseHelper, you might need to add it.
        // return dbHelper.addCourse(course);
        return -1; // Placeholder
    }

    public Course getCourse(long id) {
        // This method is missing in the provided DatabaseHelper, you might need to add it.
        // return dbHelper.getCourse(id);
        return null; // Placeholder
    }

    public List<Course> getAllCourses() {
        return dbHelper.getAllCoursesWithEnrollmentCount();
    }

    public List<Course> getCoursesByFaculty(long facultyId) {
        // This method is missing in the provided DatabaseHelper, you might need to add it.
        // return dbHelper.getCoursesByFaculty(facultyId);
        return null; // Placeholder
    }

    public int updateCourse(Course course) {
        // This method is missing in the provided DatabaseHelper, you might need to add it.
        // return dbHelper.updateCourse(course);
        return 0; // Placeholder
    }

    public void deleteCourse(long id) {
        // This method is missing in the provided DatabaseHelper, you might need to add it.
        // dbHelper.deleteCourse(id);
    }


    // ========== ENROLLMENT OPERATIONS ==========

    public long enrollStudentInCourse(String studentId, long courseId, String enrollmentDate) {
        return dbHelper.enrollStudentInCourse(studentId, courseId, enrollmentDate);
    }

    public boolean isStudentEnrolled(String studentId, long courseId) {
        return dbHelper.isStudentEnrolled(studentId, courseId);
    }

    public List<Course> getCoursesByStudent(String studentId) {
        return dbHelper.getCoursesByStudent(studentId);
    }

    public List<Student> getStudentsByCourse(long courseId) {
        return dbHelper.getStudentsByCourse(courseId);
    }

    public int updateStudentGrade(String studentId, long courseId, String grade) {
        return dbHelper.updateStudentGrade(studentId, courseId, grade);
    }

    public void unenrollStudent(String studentId, long courseId) {
        dbHelper.unenrollStudent(studentId, courseId);
    }

    public int getEnrollmentCountByCourse(long courseId) {
        return dbHelper.getEnrollmentCountByCourse(courseId);
    }

    public int getEnrollmentCountByStudent(String studentId) {
        return dbHelper.getEnrollmentCountByStudent(studentId);
    }


    // ========== General Methods ==========
    public void close() {
        dbHelper.close();
    }
}
