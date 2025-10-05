package com.example.navigationproject.model;

import java.io.Serializable;

public class Student implements Serializable {
    private String id;
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String gender; // ADD THIS
    private String phone; // ADD THIS

    public Student(String username, String email, String password, String confirmPassword) {
        this.id = generateId();
        this.username = username;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.gender = "Not specified"; // Default value
        this.phone = "Not provided"; // Default value
    }

    // New constructor with all fields
    public Student(String username, String email, String password, String confirmPassword, String gender, String phone) {
        this.id = generateId();
        this.username = username;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.gender = gender;
        this.phone = phone;
    }

    private String generateId() {
        return "STU" + System.currentTimeMillis();
    }

    // Getters and setters
    public String getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getGender() { return gender; } // ADD THIS
    public void setGender(String gender) { this.gender = gender; } // ADD THIS
    public String getPhone() { return phone; } // ADD THIS
    public void setPhone(String phone) { this.phone = phone; } // ADD THIS

    @Override
    public String toString() {
        return "Student{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", gender='" + gender + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}