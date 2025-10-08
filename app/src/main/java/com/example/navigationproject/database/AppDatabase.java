package com.example.navigationproject.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.navigationproject.dao.StudentDao;
import com.example.navigationproject.model.Student;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 1. Annotate the class to be a Room database.
//    - 'entities' lists all the table classes.
//    - 'version' is for database migrations. Start with 1.
//    - 'exportSchema' can be set to false to avoid a build warning.
@Database(entities = {Student.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // 2. Define an abstract method for each DAO. Room will generate the implementation.
    public abstract StudentDao studentDao();

    // 3. Create a single, static instance of the database (Singleton pattern).
    //    'volatile' ensures the value is always up-to-date for all threads.
    private static volatile AppDatabase INSTANCE;

    // 4. Create a thread pool for running database operations in the background.
    //    This prevents the UI from freezing.
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // 5. Create the singleton 'getDatabase' method.
    //    This method creates the database instance if it doesn't exist yet.
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "student_database")
                            // .addMigrations(...) // For future schema changes
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
