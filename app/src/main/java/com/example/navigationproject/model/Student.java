package com.example.navigationproject.model;

import java.io.Serializable;

public class Student implements Serializable {
    private String id;
    private String username;
    private String email;
    private String password;
    private String gender;
    private String phone;
    private long facultyId;
    private String facultyName;

    // --- ADDED FIELDS ---
    private String enrollmentDate;
    private String grade;
    private int courseCount;

    public Student(String username, String email, String password, String gender, String phone) {
        this.id = generateId();
        this.username = username;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.phone = phone;
    }

    // This constructor might be redundant if the confirmPassword is only used for validation and not stored.
    // Kept for compatibility if it's used elsewhere.
    public Student(String username, String email, String password, String confirmPassword, String gender, String phone) {
        this.id = generateId();
        this.username = username;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.phone = phone;
    }

    private String generateId() {
        // A more robust unique ID generation might be needed in a real-world app,
        // but this is fine for this example.
        return "STU" + System.currentTimeMillis();
    }

    // --- GETTERS AND SETTERS ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public long getFacultyId() { return facultyId; }
    public void setFacultyId(long facultyId) { this.facultyId = facultyId; }
    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    // --- GETTERS AND SETTERS FOR NEW FIELDS ---
    public String getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(String enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public int getCourseCount() { return courseCount; }
    public void setCourseCount(int courseCount) { this.courseCount = courseCount; }


    @Override
    public String toString() {
        // Updated toString to be more informative
        return "Student{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", facultyId=" + facultyId +
                ", facultyName='" + facultyName + '\'' +
                ", courseCount=" + courseCount +
                '}';
    }
}
