package com.my.mytodo.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.my.mytodo.R;
import com.my.mytodo.model.Task;
import com.my.mytodo.utils.AppDatabase;
import com.my.mytodo.activities.LoginActivity;
import com.my.mytodo.activities.TaskMain;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment {

    private ProgressBar progressBar;
    private TextView tvProgressPercent, tvProgressText, progressCircular;
    private Button btnViewTask;

    private AppDatabase db;
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        progressBar = view.findViewById(R.id.progressBar);
        tvProgressPercent = view.findViewById(R.id.tvProgressPercent);
        tvProgressText = view.findViewById(R.id.tvProgressText);
        btnViewTask = view.findViewById(R.id.btnViewTask);
        progressCircular = view.findViewById(R.id.progressCircular);

        db = AppDatabase.getInstance(getContext());

        // Get logged-in user ID
        SharedPreferences prefs = requireContext().getSharedPreferences("mytodo_prefs", 0);
        userId = LoginActivity.getLoggedInUserId(prefs);

        btnViewTask.setOnClickListener(v ->
                startActivity(new android.content.Intent(getActivity(), TaskMain.class))
        );

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateProgress();
    }

    public void updateProgress() {
        new Thread(() -> {
            // Get today's date in the same format as stored in database
            String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // Get today's tasks for the user
            List<Task> tasks = db.taskDao().getTasksByUserAndDate(userId, todayDate);

            int progressValue;
            if (tasks.isEmpty()) {
                progressValue = 0;
            } else {
                int completed = 0;
                for (Task t : tasks) {
                    if (t.completed) completed++;
                }
                progressValue = (int) ((completed / (float) tasks.size()) * 100);
            }

            final int finalProgressValue = progressValue;
            final List<Task> finalTasks = tasks;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    progressBar.setProgress(finalProgressValue);
                    tvProgressPercent.setText(finalProgressValue + "%");
                    progressCircular.setText(finalProgressValue + "%");

                    // Update progress text based on completion
                    if (finalTasks.isEmpty()) {
                        tvProgressText.setText("No tasks for today!");
                    } else if (finalProgressValue == 100) {
                        tvProgressText.setText("All tasks completed! Great job!");
                    } else if (finalProgressValue >= 70) {
                        tvProgressText.setText("Your today's task almost done!");
                    } else if (finalProgressValue >= 40) {
                        tvProgressText.setText("Making good progress!");
                    } else {
                        tvProgressText.setText("Let's start your day!");
                    }
                });
            }
        }).start();
    }
}