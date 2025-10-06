package com.my.mytodo.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import com.my.mytodo.model.Task;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate ASC")
    List<Task> getTasksByUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate = :date ORDER BY id DESC")
    List<Task> getTasksByUserAndDate(int userId, String date);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate = :date ORDER BY id DESC")
    LiveData<List<Task>> getTasksByUserAndDateLiveData(int userId, String date);
}
