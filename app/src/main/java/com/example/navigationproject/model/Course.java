package com.example.navigationproject.model;

import java.io.Serializable;

public class Course implements Serializable {
    private long id;
    private String courseName;
    private String courseCode;
    private int credits;
    private long facultyId;
    private String facultyName;

    // --- ADDED/UPDATED FIELDS ---
    private String enrollmentDate;
    private String grade;
    private int enrollmentCount;

    public Course() {}

    public Course(long id, String courseName, String courseCode, int credits, long facultyId) {
        this.id = id;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.credits = credits;
        this.facultyId = facultyId;
    }

    public Course(String courseName, String courseCode, int credits, long facultyId) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.credits = credits;
        this.facultyId = facultyId;
    }

    // Add new constructor with enrollment info
    public Course(long id, String courseName, String courseCode, int credits, long facultyId, String enrollmentDate, String grade) {
        this.id = id;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.credits = credits;
        this.facultyId = facultyId;
        this.enrollmentDate = enrollmentDate;
        this.grade = grade;
    }


    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public long getFacultyId() { return facultyId; }
    public void setFacultyId(long facultyId) { this.facultyId = facultyId; }
    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    // --- GETTERS AND SETTERS FOR NEW FIELDS ---
    public String getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(String enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public int getEnrollmentCount() { return enrollmentCount; }
    public void setEnrollmentCount(int enrollmentCount) { this.enrollmentCount = enrollmentCount; }


    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + credits + " credits)";
    }
}
