package com.example.navigationproject.model;

import java.io.Serializable;

public class Faculty implements Serializable {
    private long id;
    private String facultyName;
    private String deanName;

    public Faculty() {}

    public Faculty(long id, String facultyName, String deanName) {
        this.id = id;
        this.facultyName = facultyName;
        this.deanName = deanName;
    }

    public Faculty(String facultyName, String deanName) {
        this.facultyName = facultyName;
        this.deanName = deanName;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }
    public String getDeanName() { return deanName; }
    public void setDeanName(String deanName) { this.deanName = deanName; }

    @Override
    public String toString() {
        return facultyName;
    }
}