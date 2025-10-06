package com.my.mytodo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public String title;
    public String description;
    public String dueDate;
    public String tags;
    public boolean completed;
    public String category;
    public long timestamp;
}
