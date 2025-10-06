package com.my.mytodo.activities;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.my.mytodo.R;
import com.my.mytodo.model.Task;
import com.my.mytodo.utils.AppDatabase;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etDueDate, etCategory, etTags;
    private Button btnAddTask;

    private AppDatabase db;
    private int userId;

    private static final String PREFS_NAME = "mytodo_prefs";
    private static final String KEY_USER_ID = "user_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make sure the status bar is visible
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);

        setContentView(R.layout.activity_add_task);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        etCategory = findViewById(R.id.etCategory);
        etTags = findViewById(R.id.etTags);
        btnAddTask = findViewById(R.id.btnAddTask);

        db = AppDatabase.getInstance(this);

        // Get logged-in user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);
        if (userId == -1) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Disable typing on due date and show DatePicker
        etDueDate.setFocusable(false);
        etDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });

        btnAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                String formattedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                etDueDate.setText(formattedDate);
            }
        }, year, month, day);

        datePickerDialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String tags = etTags.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        Task task = new Task();
        task.userId = userId;            // Assign logged-in user ID
        task.title = title;
        task.description = description;
        task.dueDate = dueDate;
        task.category = category;
        task.tags = tags;
        task.completed = false;
        task.timestamp = System.currentTimeMillis();

        db.taskDao().insert(task);

        Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
        finish(); // Return to MainActivity
    }
}
