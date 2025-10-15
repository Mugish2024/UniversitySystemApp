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
    private static final int DATABASE_VERSION = 4; // Incremented version
    private static final String DATABASE_NAME = "StudentManager.db";

    // --- TABLE: faculties ---
    private static final String TABLE_FACULTIES = "faculties";
    private static final String COLUMN_FACULTY_ID = "id";
    private static final String COLUMN_FACULTY_NAME = "faculty_name";
    private static final String COLUMN_FACULTY_DEAN = "dean_name";

    // --- TABLE: students ---
    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_STUDENT_ID_PK = "id"; // Renamed for clarity
    private static final String COLUMN_STUDENT_USERNAME = "username";
    private static final String COLUMN_STUDENT_EMAIL = "email";
    private static final String COLUMN_STUDENT_PASSWORD = "password";
    private static final String COLUMN_STUDENT_GENDER = "gender";
    private static final String COLUMN_STUDENT_PHONE = "phone";
    private static final String COLUMN_STUDENT_FACULTY_ID_FK = "faculty_id";

    // --- TABLE: courses ---
    private static final String TABLE_COURSES = "courses";
    private static final String COLUMN_COURSE_ID_PK = "id"; // Renamed for clarity
    private static final String COLUMN_COURSE_NAME = "course_name";
    private static final String COLUMN_COURSE_CODE = "course_code";
    private static final String COLUMN_COURSE_CREDITS = "credits";
    private static final String COLUMN_COURSE_FACULTY_ID_FK = "faculty_id";

    // --- TABLE: enrollments ---
    private static final String TABLE_ENROLLMENTS = "enrollments";
    private static final String COLUMN_ENROLLMENT_ID = "id";
    private static final String COLUMN_ENROLLMENT_STUDENT_ID_FK = "student_id";
    private static final String COLUMN_ENROLLMENT_COURSE_ID_FK = "course_id";
    private static final String COLUMN_ENROLLMENT_DATE = "enrollment_date";
    private static final String COLUMN_GRADE = "grade";


    // --- CREATE TABLE STATEMENTS ---
    private static final String CREATE_FACULTIES_TABLE =
            "CREATE TABLE " + TABLE_FACULTIES + "("
                    + COLUMN_FACULTY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_FACULTY_NAME + " TEXT UNIQUE,"
                    + COLUMN_FACULTY_DEAN + " TEXT" + ")";

    private static final String CREATE_STUDENTS_TABLE =
            "CREATE TABLE " + TABLE_STUDENTS + "("
                    + COLUMN_STUDENT_ID_PK + " TEXT PRIMARY KEY,"
                    + COLUMN_STUDENT_USERNAME + " TEXT UNIQUE,"
                    + COLUMN_STUDENT_EMAIL + " TEXT UNIQUE,"
                    + COLUMN_STUDENT_PASSWORD + " TEXT,"
                    + COLUMN_STUDENT_GENDER + " TEXT,"
                    + COLUMN_STUDENT_PHONE + " TEXT,"
                    + COLUMN_STUDENT_FACULTY_ID_FK + " INTEGER,"
                    + "FOREIGN KEY(" + COLUMN_STUDENT_FACULTY_ID_FK + ") REFERENCES " + TABLE_FACULTIES + "(" + COLUMN_FACULTY_ID + ")" + ")";

    private static final String CREATE_COURSES_TABLE =
            "CREATE TABLE " + TABLE_COURSES + "("
                    + COLUMN_COURSE_ID_PK + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_COURSE_NAME + " TEXT,"
                    + COLUMN_COURSE_CODE + " TEXT,"
                    + COLUMN_COURSE_CREDITS + " INTEGER,"
                    + COLUMN_COURSE_FACULTY_ID_FK + " INTEGER,"
                    + "FOREIGN KEY(" + COLUMN_COURSE_FACULTY_ID_FK + ") REFERENCES " + TABLE_FACULTIES + "(" + COLUMN_FACULTY_ID + ")" + ")";

    private static final String CREATE_ENROLLMENTS_TABLE =
            "CREATE TABLE " + TABLE_ENROLLMENTS + "("
                    + COLUMN_ENROLLMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_ENROLLMENT_STUDENT_ID_FK + " TEXT,"
                    + COLUMN_ENROLLMENT_COURSE_ID_FK + " INTEGER,"
                    + COLUMN_ENROLLMENT_DATE + " TEXT,"
                    + COLUMN_GRADE + " TEXT,"
                    + "FOREIGN KEY(" + COLUMN_ENROLLMENT_STUDENT_ID_FK + ") REFERENCES " + TABLE_STUDENTS + "(" + COLUMN_STUDENT_ID_PK + "),"
                    + "FOREIGN KEY(" + COLUMN_ENROLLMENT_COURSE_ID_FK + ") REFERENCES " + TABLE_COURSES + "(" + COLUMN_COURSE_ID_PK + "),"
                    + "UNIQUE(" + COLUMN_ENROLLMENT_STUDENT_ID_FK + ", " + COLUMN_ENROLLMENT_COURSE_ID_FK + ")"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_FACULTIES_TABLE);
        db.execSQL(CREATE_STUDENTS_TABLE);
        db.execSQL(CREATE_COURSES_TABLE);
        db.execSQL(CREATE_ENROLLMENTS_TABLE);
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENROLLMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FACULTIES);
        onCreate(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // Insert sample faculties
        ContentValues facultyValues = new ContentValues();
        facultyValues.put(COLUMN_FACULTY_NAME, "Computer Science");
        facultyValues.put(COLUMN_FACULTY_DEAN, "Dr. Alan Turing");
        long csFacultyId = db.insert(TABLE_FACULTIES, null, facultyValues);

        facultyValues.clear();
        facultyValues.put(COLUMN_FACULTY_NAME, "Business Administration");
        facultyValues.put(COLUMN_FACULTY_DEAN, "Dr. Adam Smith");
        long baFacultyId = db.insert(TABLE_FACULTIES, null, facultyValues);

        // Insert sample students
        ContentValues studentValues = new ContentValues();
        String studentId = "STU123456789";
        studentValues.put(COLUMN_STUDENT_ID_PK, studentId);
        studentValues.put(COLUMN_STUDENT_USERNAME, "john.doe");
        studentValues.put(COLUMN_STUDENT_EMAIL, "john.doe@example.com");
        studentValues.put(COLUMN_STUDENT_PASSWORD, "password123");
        studentValues.put(COLUMN_STUDENT_GENDER, "Male");
        studentValues.put(COLUMN_STUDENT_PHONE, "123-456-7890");
        studentValues.put(COLUMN_STUDENT_FACULTY_ID_FK, csFacultyId);
        db.insert(TABLE_STUDENTS, null, studentValues);


        // Insert sample courses
        ContentValues courseValues = new ContentValues();
        courseValues.put(COLUMN_COURSE_NAME, "Introduction to Programming");
        courseValues.put(COLUMN_COURSE_CODE, "CS101");
        courseValues.put(COLUMN_COURSE_CREDITS, 3);
        courseValues.put(COLUMN_COURSE_FACULTY_ID_FK, csFacultyId);
        long courseId1 = db.insert(TABLE_COURSES, null, courseValues);

        courseValues.clear();
        courseValues.put(COLUMN_COURSE_NAME, "Data Structures");
        courseValues.put(COLUMN_COURSE_CODE, "CS201");
        courseValues.put(COLUMN_COURSE_CREDITS, 4);
        courseValues.put(COLUMN_COURSE_FACULTY_ID_FK, csFacultyId);
        long courseId2 = db.insert(TABLE_COURSES, null, courseValues);


        // Insert sample enrollments
        ContentValues enrollmentValues = new ContentValues();
        enrollmentValues.put(COLUMN_ENROLLMENT_STUDENT_ID_FK, studentId);
        enrollmentValues.put(COLUMN_ENROLLMENT_COURSE_ID_FK, courseId1);
        enrollmentValues.put(COLUMN_ENROLLMENT_DATE, "2024-01-15");
        enrollmentValues.put(COLUMN_GRADE, "A");
        db.insert(TABLE_ENROLLMENTS, null, enrollmentValues);

        enrollmentValues.clear();
        enrollmentValues.put(COLUMN_ENROLLMENT_STUDENT_ID_FK, studentId);
        enrollmentValues.put(COLUMN_ENROLLMENT_COURSE_ID_FK, courseId2);
        enrollmentValues.put(COLUMN_ENROLLMENT_DATE, "2024-01-15");
        enrollmentValues.put(COLUMN_GRADE, "B+");
        db.insert(TABLE_ENROLLMENTS, null, enrollmentValues);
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
        values.put(COLUMN_STUDENT_ID_PK, student.getId());
        values.put(COLUMN_STUDENT_USERNAME, student.getUsername());
        values.put(COLUMN_STUDENT_EMAIL, student.getEmail());
        values.put(COLUMN_STUDENT_PASSWORD, student.getPassword());
        values.put(COLUMN_STUDENT_GENDER, student.getGender());
        values.put(COLUMN_STUDENT_PHONE, student.getPhone());
        values.put(COLUMN_STUDENT_FACULTY_ID_FK, student.getFacultyId());
        db.insert(TABLE_STUDENTS, null, values);
    }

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
        return db.update(TABLE_STUDENTS, values, COLUMN_STUDENT_ID_PK + " = ?", new String[]{student.getId()});
    }

    public void deleteStudent(String studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, COLUMN_STUDENT_ID_PK + " = ?", new String[]{studentId});
    }

    public Student getStudentById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_STUDENTS, null, COLUMN_STUDENT_ID_PK + " = ?", new String[]{id}, null, null, null);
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

    private Student createStudentFromCursor(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COLUMN_STUDENT_ID_PK);
        int usernameCol = cursor.getColumnIndex(COLUMN_STUDENT_USERNAME);
        int emailCol = cursor.getColumnIndex(COLUMN_STUDENT_EMAIL);
        int passwordCol = cursor.getColumnIndex(COLUMN_STUDENT_PASSWORD);
        int genderCol = cursor.getColumnIndex(COLUMN_STUDENT_GENDER);
        int phoneCol = cursor.getColumnIndex(COLUMN_STUDENT_PHONE);
        int facultyIdCol = cursor.getColumnIndex(COLUMN_STUDENT_FACULTY_ID_FK);

        Student student = new Student(
                cursor.getString(usernameCol),
                cursor.getString(emailCol),
                cursor.getString(passwordCol),
                cursor.getString(genderCol),
                cursor.getString(phoneCol)
        );
        student.setId(cursor.getString(idCol));
        student.setFacultyId(cursor.getLong(facultyIdCol));
        return student;
    }

    // =========================================================================================
    // ==========                           COURSE CRUD METHODS                           ==========
    // =========================================================================================

    public List<Course> getAllCoursesWithEnrollmentCount() {
        List<Course> courseList = new ArrayList<>();
        String selectQuery = "SELECT c.*, f." + COLUMN_FACULTY_NAME + ", " +
                "(SELECT COUNT(*) FROM " + TABLE_ENROLLMENTS + " e WHERE e." + COLUMN_ENROLLMENT_COURSE_ID_FK + " = c." + COLUMN_COURSE_ID_PK + ") as enrollment_count" +
                " FROM " + TABLE_COURSES + " c" +
                " LEFT JOIN " + TABLE_FACULTIES + " f ON c." + COLUMN_COURSE_FACULTY_ID_FK + " = f." + COLUMN_FACULTY_ID;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(selectQuery, null);
            if (cursor.moveToFirst()) {
                do {
                    Course course = createCourseFromCursor(cursor);
                    int facultyNameCol = cursor.getColumnIndex(COLUMN_FACULTY_NAME);
                    int enrollmentCountCol = cursor.getColumnIndex("enrollment_count");
                    if (facultyNameCol != -1) {
                        course.setFacultyName(cursor.getString(facultyNameCol));
                    }
                    if (enrollmentCountCol != -1) {
                        course.setEnrollmentCount(cursor.getInt(enrollmentCountCol));
                    }
                    courseList.add(course);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return courseList;
    }

    private Course createCourseFromCursor(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COLUMN_COURSE_ID_PK);
        int nameCol = cursor.getColumnIndex(COLUMN_COURSE_NAME);
        int codeCol = cursor.getColumnIndex(COLUMN_COURSE_CODE);
        int creditsCol = cursor.getColumnIndex(COLUMN_COURSE_CREDITS);
        int facultyIdCol = cursor.getColumnIndex(COLUMN_COURSE_FACULTY_ID_FK);

        return new Course(
                cursor.getLong(idCol),
                cursor.getString(nameCol),
                cursor.getString(codeCol),
                cursor.getInt(creditsCol),
                cursor.getLong(facultyIdCol)
        );
    }

    // =========================================================================================
    // ==========                       ENROLLMENT CRUD METHODS                         ==========
    // =========================================================================================

    public long enrollStudentInCourse(String studentId, long courseId, String enrollmentDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ENROLLMENT_STUDENT_ID_FK, studentId);
        values.put(COLUMN_ENROLLMENT_COURSE_ID_FK, courseId);
        values.put(COLUMN_ENROLLMENT_DATE, enrollmentDate);
        values.put(COLUMN_GRADE, "Not Graded"); // Default grade

        return db.insert(TABLE_ENROLLMENTS, null, values);
    }

    public boolean isStudentEnrolled(String studentId, long courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_ENROLLMENTS,
                    new String[]{COLUMN_ENROLLMENT_ID},
                    COLUMN_ENROLLMENT_STUDENT_ID_FK + " = ? AND " + COLUMN_ENROLLMENT_COURSE_ID_FK + " = ?",
                    new String[]{studentId, String.valueOf(courseId)},
                    null, null, null, null);
            return cursor != null && cursor.getCount() > 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public List<Course> getCoursesByStudent(String studentId) {
        List<Course> courseList = new ArrayList<>();
        String selectQuery = "SELECT c.*, e." + COLUMN_ENROLLMENT_DATE + ", e." + COLUMN_GRADE +
                " FROM " + TABLE_COURSES + " c " +
                "INNER JOIN " + TABLE_ENROLLMENTS + " e ON c." + COLUMN_COURSE_ID_PK + " = e." + COLUMN_ENROLLMENT_COURSE_ID_FK +
                " WHERE e." + COLUMN_ENROLLMENT_STUDENT_ID_FK + " = ?";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(selectQuery, new String[]{studentId});
            if (cursor.moveToFirst()) {
                do {
                    Course course = createCourseFromCursor(cursor);
                    int dateCol = cursor.getColumnIndex(COLUMN_ENROLLMENT_DATE);
                    int gradeCol = cursor.getColumnIndex(COLUMN_GRADE);
                    course.setEnrollmentDate(cursor.getString(dateCol));
                    course.setGrade(cursor.getString(gradeCol));
                    courseList.add(course);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return courseList;
    }

    public List<Student> getStudentsByCourse(long courseId) {
        List<Student> studentList = new ArrayList<>();
        String selectQuery = "SELECT s.*, e." + COLUMN_ENROLLMENT_DATE + ", e." + COLUMN_GRADE +
                " FROM " + TABLE_STUDENTS + " s " +
                "INNER JOIN " + TABLE_ENROLLMENTS + " e ON s." + COLUMN_STUDENT_ID_PK + " = e." + COLUMN_ENROLLMENT_STUDENT_ID_FK +
                " WHERE e." + COLUMN_ENROLLMENT_COURSE_ID_FK + " = ?";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(courseId)});
            if (cursor.moveToFirst()) {
                do {
                    Student student = createStudentFromCursor(cursor);
                    int dateCol = cursor.getColumnIndex(COLUMN_ENROLLMENT_DATE);
                    int gradeCol = cursor.getColumnIndex(COLUMN_GRADE);
                    student.setEnrollmentDate(cursor.getString(dateCol));
                    student.setGrade(cursor.getString(gradeCol));
                    studentList.add(student);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return studentList;
    }

    public int updateStudentGrade(String studentId, long courseId, String grade) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_GRADE, grade);

        return db.update(TABLE_ENROLLMENTS, values,
                COLUMN_ENROLLMENT_STUDENT_ID_FK + " = ? AND " + COLUMN_ENROLLMENT_COURSE_ID_FK + " = ?",
                new String[]{studentId, String.valueOf(courseId)});
    }

    public void unenrollStudent(String studentId, long courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ENROLLMENTS,
                COLUMN_ENROLLMENT_STUDENT_ID_FK + " = ? AND " + COLUMN_ENROLLMENT_COURSE_ID_FK + " = ?",
                new String[]{studentId, String.valueOf(courseId)});
    }

    public int getEnrollmentCountByCourse(long courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_ENROLLMENTS,
                    new String[]{COLUMN_ENROLLMENT_ID},
                    COLUMN_ENROLLMENT_COURSE_ID_FK + " = ?",
                    new String[]{String.valueOf(courseId)},
                    null, null, null);
            return cursor != null ? cursor.getCount() : 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public int getEnrollmentCountByStudent(String studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_ENROLLMENTS,
                    new String[]{COLUMN_ENROLLMENT_ID},
                    COLUMN_ENROLLMENT_STUDENT_ID_FK + " = ?",
                    new String[]{studentId},
                    null, null, null);
            return cursor != null ? cursor.getCount() : 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }
}
