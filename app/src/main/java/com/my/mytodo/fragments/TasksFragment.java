package com.my.mytodo.fragments;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.my.mytodo.R;
import com.my.mytodo.adapters.TaskAdapter;
import com.my.mytodo.model.Task;
import com.my.mytodo.utils.AppDatabase;
import com.my.mytodo.activities.AddTaskActivity;

import java.util.Calendar;
import java.util.List;

public class TasksFragment extends Fragment implements TaskAdapter.TaskUpdateListener {

    private FloatingActionButton fabAddTask;
    private RecyclerView rvTasks;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private AppDatabase db;

    private static final String PREFS_NAME = "mytodo_prefs";
    private static final String KEY_USER_ID = "user_id";
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        db = AppDatabase.getInstance(getContext());

        rvTasks = view.findViewById(R.id.rvTasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));

        if (userId != -1) {
            taskList = db.taskDao().getTasksByUser(userId);
        } else {
            taskList = new java.util.ArrayList<>();
        }

        adapter = new TaskAdapter(getContext(), taskList, this);
        rvTasks.setAdapter(adapter);


        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshTasks();
    }

    @Override
    public void onTaskUpdated(Task task) {
        task.completed = true;
        db.taskDao().update(task);
        refreshTasks();
    }

    @Override
    public void onTaskDeleted(Task task) {
        db.taskDao().delete(task);
        refreshTasks();
    }

    @Override
    public void onTaskUndo(Task task) {
        task.completed = false;
        db.taskDao().update(task);
        refreshTasks();
    }

    @Override
    public void onTaskUpdate(Task task) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_update_task, null);

        EditText etTitle = dialogView.findViewById(R.id.etUpdateTitle);
        EditText etDescription = dialogView.findViewById(R.id.etUpdateDescription);
        EditText etCategory = dialogView.findViewById(R.id.etUpdateCategory);
        EditText etDueDate = dialogView.findViewById(R.id.etUpdateDueDate);

        etTitle.setText(task.title);
        etDescription.setText(task.description);
        etCategory.setText(task.category);
        etDueDate.setText(task.dueDate);

        etDueDate.setFocusable(false);
        etDueDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            if (task.dueDate != null && task.dueDate.contains("-")) {
                String[] parts = task.dueDate.split("-");
                try {
                    int year = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int day = Integer.parseInt(parts[2]);
                    calendar.set(year, month, day);
                } catch (Exception ignored) {}
            }

            new DatePickerDialog(getContext(),
                    (view, y, m, d) -> etDueDate.setText(String.format("%04d-%02d-%02d", y, m + 1, d)),
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        new AlertDialog.Builder(requireContext())
                .setTitle("Update Task")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    task.title = etTitle.getText().toString().trim();
                    task.description = etDescription.getText().toString().trim();
                    task.category = etCategory.getText().toString().trim();
                    task.dueDate = etDueDate.getText().toString().trim();
                    db.taskDao().update(task);
                    refreshTasks();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshTasks() {
        if (userId != -1) {
            taskList.clear();
            taskList.addAll(db.taskDao().getTasksByUser(userId));
            adapter.notifyDataSetChanged();
        }
    }
}
