package com.example.navigationproject.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // --- DATABASE CONFIGURATION ---
    private static final int DATABASE_VERSION = 3;
    private static final String DATABASE_NAME = "StudentManager.db";

    // --- TABLE: faculties ---
    private static final String TABLE_FACULTIES = "faculties";
    private static final String COLUMN_FACULTY_ID = "id";
    private static final String COLUMN_FACULTY_NAME = "faculty_name";
    private static final String COLUMN_FACULTY_DEAN = "dean_name";

    // --- TABLE: students ---
    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_STUDENT_ID = "id";
    private static final String COLUMN_STUDENT_USERNAME = "username";
    private static final String COLUMN_STUDENT_EMAIL = "email";
    private static final String COLUMN_STUDENT_PASSWORD = "password";
    private static final String COLUMN_STUDENT_GENDER = "gender";
    private static final String COLUMN_STUDENT_PHONE = "phone";
    private static final String COLUMN_STUDENT_FACULTY_ID_FK = "faculty_id";

    // --- TABLE: courses ---
    private static final String TABLE_COURSES = "courses";
    private static final String COLUMN_COURSE_ID = "id";
    private static final String COLUMN_COURSE_NAME = "course_name";
    private static final String COLUMN_COURSE_CODE = "course_code";
    private static final String COLUMN_COURSE_CREDITS = "credits";
    private static final String COLUMN_COURSE_FACULTY_ID_FK = "faculty_id";

    // --- CREATE TABLE STATEMENTS ---
    private static final String CREATE_FACULTIES_TABLE =
            "CREATE TABLE " + TABLE_FACULTIES + "("
                    + COLUMN_FACULTY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_FACULTY_NAME + " TEXT UNIQUE,"
                    + COLUMN_FACULTY_DEAN + " TEXT" + ")";

    private static final String CREATE_STUDENTS_TABLE =
            "CREATE TABLE " + TABLE_STUDENTS + "("
                    + COLUMN_STUDENT_ID + " TEXT PRIMARY KEY,"
                    + COLUMN_STUDENT_USERNAME + " TEXT UNIQUE,"
                    + COLUMN_STUDENT_EMAIL + " TEXT UNIQUE,"
                    + COLUMN_STUDENT_PASSWORD + " TEXT,"
                    + COLUMN_STUDENT_GENDER + " TEXT,"
                    + COLUMN_STUDENT_PHONE + " TEXT,"
                    + COLUMN_STUDENT_FACULTY_ID_FK + " INTEGER,"
                    + "FOREIGN KEY(" + COLUMN_STUDENT_FACULTY_ID_FK + ") REFERENCES " + TABLE_FACULTIES + "(" + COLUMN_FACULTY_ID + ")" + ")";

    private static final String CREATE_COURSES_TABLE =
            "CREATE TABLE " + TABLE_COURSES + "("
                    + COLUMN_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_COURSE_NAME + " TEXT,"
                    + COLUMN_COURSE_CODE + " TEXT,"
                    + COLUMN_COURSE_CREDITS + " INTEGER,"
                    + COLUMN_COURSE_FACULTY_ID_FK + " INTEGER,"
                    + "FOREIGN KEY(" + COLUMN_COURSE_FACULTY_ID_FK + ") REFERENCES " + TABLE_FACULTIES + "(" + COLUMN_FACULTY_ID + ")" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_FACULTIES_TABLE);
        db.execSQL(CREATE_STUDENTS_TABLE);
        db.execSQL(CREATE_COURSES_TABLE);
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FACULTIES);
        onCreate(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_FACULTY_NAME, "Computer Science");
        values.put(COLUMN_FACULTY_DEAN, "Dr. Alan Turing");
        db.insert(TABLE_FACULTIES, null, values);

        values.clear();
        values.put(COLUMN_FACULTY_NAME, "Business Administration");
        values.put(COLUMN_FACULTY_DEAN, "Dr. Adam Smith");
        db.insert(TABLE_FACULTIES, null, values);
    }

    // =========================================================================================
    // ==========                           FACULTY CRUD METHODS                          ==========
    // =========================================================================================

    public long addFaculty(Faculty faculty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FACULTY_NAME, faculty.getFacultyName());
        values.put(COLUMN_FACULTY_DEAN, faculty.getDeanName());
        return db.insert(TABLE_FACULTIES, null, values);
    }

    // *** ADDED THIS METHOD ***
    public Faculty getFaculty(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_FACULTIES, null, COLUMN_FACULTY_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return createFacultyFromCursor(cursor);
            }
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public List<Faculty> getAllFaculties() {
        List<Faculty> facultyList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_FACULTIES, null);
            if (cursor.moveToFirst()) {
                do {
                    facultyList.add(createFacultyFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return facultyList;
    }

    public int updateFaculty(Faculty faculty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FACULTY_NAME, faculty.getFacultyName());
        values.put(COLUMN_FACULTY_DEAN, faculty.getDeanName());
        return db.update(TABLE_FACULTIES, values, COLUMN_FACULTY_ID + " = ?", new String[]{String.valueOf(faculty.getId())});
    }

    public void deleteFaculty(long facultyId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_COURSES, COLUMN_COURSE_FACULTY_ID_FK + " = ?", new String[]{String.valueOf(facultyId)});
        db.delete(TABLE_FACULTIES, COLUMN_FACULTY_ID + " = ?", new String[]{String.valueOf(facultyId)});
    }

    private Faculty createFacultyFromCursor(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COLUMN_FACULTY_ID);
        int nameCol = cursor.getColumnIndex(COLUMN_FACULTY_NAME);
        int deanCol = cursor.getColumnIndex(COLUMN_FACULTY_DEAN);
        return new Faculty(cursor.getLong(idCol), cursor.getString(nameCol), cursor.getString(deanCol));
    }

    // =========================================================================================
    // ==========                           STUDENT CRUD METHODS                          ==========
    // =========================================================================================

    public void addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_ID, student.getId());
        values.put(COLUMN_STUDENT_USERNAME, student.getUsername());
        values.put(COLUMN_STUDENT_EMAIL, student.getEmail());
        values.put(COLUMN_STUDENT_PASSWORD, student.getPassword());
        values.put(COLUMN_STUDENT_GENDER, student.getGender());
        values.put(COLUMN_STUDENT_PHONE, student.getPhone());
        values.put(COLUMN_STUDENT_FACULTY_ID_FK, student.getFacultyId());
        db.insert(TABLE_STUDENTS, null, values);
    }

    // *** ADDED THIS METHOD ***
    public Student getStudent(String usernameOrEmail, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String selection = "(" + COLUMN_STUDENT_USERNAME + " = ? OR " + COLUMN_STUDENT_EMAIL + " = ?) AND " + COLUMN_STUDENT_PASSWORD + " = ?";
            String[] selectionArgs = {usernameOrEmail, usernameOrEmail, password};
            cursor = db.query(TABLE_STUDENTS, null, selection, selectionArgs, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return createStudentFromCursor(cursor);
            }
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_USERNAME, student.getUsername());
        values.put(COLUMN_STUDENT_EMAIL, student.getEmail());
        values.put(COLUMN_STUDENT_PASSWORD, student.getPassword());
        values.put(COLUMN_STUDENT_GENDER, student.getGender());
        values.put(COLUMN_STUDENT_PHONE, student.getPhone());
        values.put(COLUMN_STUDENT_FACULTY_ID_FK, student.getFacultyId());
        return db.update(TABLE_STUDENTS, values, COLUMN_STUDENT_ID + " = ?", new String[]{student.getId()});
    }

    public void deleteStudent(String studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, COLUMN_STUDENT_ID + " = ?", new String[]{studentId});
    }

    public Student getStudentById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_STUDENTS, null, COLUMN_STUDENT_ID + " = ?", new String[]{id}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return createStudentFromCursor(cursor);
            }
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        String selectQuery = "SELECT s.*, f." + COLUMN_FACULTY_NAME +
                " FROM " + TABLE_STUDENTS + " s " +
                "LEFT JOIN " + TABLE_FACULTIES + " f ON s." + COLUMN_STUDENT_FACULTY_ID_FK + " = f." + COLUMN_FACULTY_ID;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(selectQuery, null);
            if (cursor.moveToFirst()) {
                do {
                    studentList.add(createStudentFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return studentList;
    }

    public List<Student> getStudentsByFaculty(long facultyId) {
        List<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_STUDENTS, null, COLUMN_STUDENT_FACULTY_ID_FK + " = ?", new String[]{String.valueOf(facultyId)}, null, null, null);
            if (cursor.moveToFirst()) {
                do {
                    studentList.add(createStudentFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return studentList;
    }

    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_STUDENTS, new String[]{COLUMN_STUDENT_ID}, COLUMN_STUDENT_USERNAME + " = ?", new String[]{username}, null, null, null);
            return cursor.getCount() > 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_STUDENTS, new String[]{COLUMN_STUDENT_ID}, COLUMN_STUDENT_EMAIL + " = ?", new String[]{email}, null, null, null);
            return cursor.getCount() > 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private Student createStudentFromCursor(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COLUMN_STUDENT_ID);
        int usernameCol = cursor.getColumnIndex(COLUMN_STUDENT_USERNAME);
        int emailCol = cursor.getColumnIndex(COLUMN_STUDENT_EMAIL);
        int passwordCol = cursor.getColumnIndex(COLUMN_STUDENT_PASSWORD);
        int genderCol = cursor.getColumnIndex(COLUMN_STUDENT_GENDER);
        int phoneCol = cursor.getColumnIndex(COLUMN_STUDENT_PHONE);
        int facultyIdCol = cursor.getColumnIndex(COLUMN_STUDENT_FACULTY_ID_FK);
        int facultyNameCol = cursor.getColumnIndex(COLUMN_FACULTY_NAME);

        Student student = new Student(
                cursor.getString(usernameCol),
                cursor.getString(emailCol),
                cursor.getString(passwordCol),
                cursor.getString(genderCol),
                cursor.getString(phoneCol)
        );
        student.setId(cursor.getString(idCol));
        if (facultyIdCol != -1) student.setFacultyId(cursor.getLong(facultyIdCol));
        if (facultyNameCol != -1 && cursor.getString(facultyNameCol) != null) {
            student.setFacultyName(cursor.getString(facultyNameCol));
        }
        return student;
    }

    // =========================================================================================
    // ==========                            COURSE CRUD METHODS                          ==========
    // =========================================================================================

    public long addCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_NAME, course.getCourseName());
        values.put(COLUMN_COURSE_CODE, course.getCourseCode());
        values.put(COLUMN_COURSE_CREDITS, course.getCredits());
        values.put(COLUMN_COURSE_FACULTY_ID_FK, course.getFacultyId());
        return db.insert(TABLE_COURSES, null, values);
    }

    // *** ADDED THIS METHOD ***
    public Course getCourse(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_COURSES, null, COLUMN_COURSE_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return createCourseFromCursor(cursor);
            }
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public List<Course> getCoursesByFaculty(long facultyId) {
        List<Course> courseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_COURSES, null, COLUMN_COURSE_FACULTY_ID_FK + " = ?", new String[]{String.valueOf(facultyId)}, null, null, null);
            if (cursor.moveToFirst()) {
                do {
                    courseList.add(createCourseFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return courseList;
    }

    public List<Course> getAllCourses() {
        List<Course> courseList = new ArrayList<>();
        String selectQuery = "SELECT c.*, f." + COLUMN_FACULTY_NAME +
                " FROM " + TABLE_COURSES + " c " +
                "LEFT JOIN " + TABLE_FACULTIES + " f ON c." + COLUMN_COURSE_FACULTY_ID_FK + " = f." + COLUMN_FACULTY_ID;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(selectQuery, null);
            if (cursor.moveToFirst()) {
                do {
                    courseList.add(createCourseFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return courseList;
    }

    public int updateCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_NAME, course.getCourseName());
        values.put(COLUMN_COURSE_CODE, course.getCourseCode());
        values.put(COLUMN_COURSE_CREDITS, course.getCredits());
        values.put(COLUMN_COURSE_FACULTY_ID_FK, course.getFacultyId());
        return db.update(TABLE_COURSES, values, COLUMN_COURSE_ID + " = ?", new String[]{String.valueOf(course.getId())});
    }

    public void deleteCourse(long courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_COURSES, COLUMN_COURSE_ID + " = ?", new String[]{String.valueOf(courseId)});
    }

    private Course createCourseFromCursor(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COLUMN_COURSE_ID);
        int nameCol = cursor.getColumnIndex(COLUMN_COURSE_NAME);
        int codeCol = cursor.getColumnIndex(COLUMN_COURSE_CODE);
        int creditsCol = cursor.getColumnIndex(COLUMN_COURSE_CREDITS);
        int facultyIdCol = cursor.getColumnIndex(COLUMN_COURSE_FACULTY_ID_FK);
        int facultyNameCol = cursor.getColumnIndex(COLUMN_FACULTY_NAME);

        Course course = new Course(
                cursor.getString(nameCol),
                cursor.getString(codeCol),
                cursor.getInt(creditsCol),
                cursor.getLong(facultyIdCol)
        );
        course.setId(cursor.getLong(idCol));
        if (facultyNameCol != -1 && cursor.getString(facultyNameCol) != null) {
            course.setFacultyName(cursor.getString(facultyNameCol));
        }
        return course;
    }
}
