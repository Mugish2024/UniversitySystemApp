package com.example.navigationproject.model;

import java.util.ArrayList;

// This class will just hold our list of students.
public class UserDataSource {

    // 'static' means this list is shared across the entire app.
    // It will remember the users you add as long as the app is running.
    public static ArrayList<Student> registeredUsers = new ArrayList<>();

}
