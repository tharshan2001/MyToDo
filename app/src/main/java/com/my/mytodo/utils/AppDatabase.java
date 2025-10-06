package com.my.mytodo.utils;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.my.mytodo.database.dao.UserDao;
import com.my.mytodo.database.dao.TaskDao;
import com.my.mytodo.model.User;
import com.my.mytodo.model.Task;

@Database(entities = {User.class, Task.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract TaskDao taskDao();

    private static AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "todo_db")
                    .allowMainThreadQueries() // Only for testing; use async in production
                    .build();
        }
        return INSTANCE;
    }
}
