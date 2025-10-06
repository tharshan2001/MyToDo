package com.my.mytodo.AdModel;

public class TaskModel {
    private String title;
    private String category;
    private String dueTime;
    private String status;

    public TaskModel(String title, String category, String dueTime, String status) {
        this.title = title;
        this.category = category;
        this.dueTime = dueTime;
        this.status = status;
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDueTime() { return dueTime; }
    public String getStatus() { return status; }
}
