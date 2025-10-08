package com.example.navigationproject.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.annotation.NonNull;

import java.io.Serializable;

// 1. @Entity annotation marks this class as a database table.
@Entity(tableName = "student_table")
public class Student implements Serializable {

    // 2. @PrimaryKey makes this field the unique ID for each row.
    //    @NonNull ensures it's never null.
    //    We remove auto-generation to use the one from the constructor.
    @PrimaryKey
    @NonNull
    private String id;

    // 3. @ColumnInfo is good practice for naming the columns in the database.
    @ColumnInfo(name = "username")
    private String username;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "password")
    private String password;

    // This field is not needed in the database table, so we can remove it
    // or mark it with @Ignore if we want to keep it in the model.
    // For simplicity, let's assume it's not needed for persistence.
    // private String confirmPassword;

    @ColumnInfo(name = "gender")
    private String gender;

    @ColumnInfo(name = "phone")
    private String phone;

    // Note: Room needs one primary constructor. Let's simplify.
    // We remove the old constructors and create one that Room can use.
    public Student(@NonNull String id, String username, String email, String password, String gender, String phone) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.phone = phone;
    }

    // A static method to create new students, ensuring an ID is always generated.
    public static Student create(String username, String email, String password, String gender, String phone) {
        String id = "STU" + System.currentTimeMillis();
        return new Student(id, username, email, password, gender, phone);
    }

    // --- GETTERS AND SETTERS ---
    // (Ensure you have getters for all fields as Room uses them)
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; } // Setter for ID is needed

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

    // confirmPassword has been removed from the persistent model,
    // so its getters/setters are also removed.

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
