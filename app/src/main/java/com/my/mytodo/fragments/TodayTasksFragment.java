package com.my.mytodo.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.my.mytodo.R;
import com.my.mytodo.activities.MainActivity;
import com.my.mytodo.adapters.TodayTaskAdapter;
import com.my.mytodo.model.Task;
import com.my.mytodo.utils.AppDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TodayTasksFragment extends Fragment implements TodayTaskAdapter.TaskCompleteListener {

    private RecyclerView rvTodayTasks;
    private TodayTaskAdapter adapter;
    private List<Task> todayTaskList;
    private AppDatabase db;

    private static final String PREFS_NAME = "mytodo_prefs";
    private static final String KEY_USER_ID = "user_id";
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_today_tasks, container, false);

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        db = AppDatabase.getInstance(getContext());

        rvTodayTasks = view.findViewById(R.id.rvTodayTasks);
        rvTodayTasks.setLayoutManager(new LinearLayoutManager(getContext()));

        todayTaskList = getTodayTasks();
        adapter = new TodayTaskAdapter(getContext(), todayTaskList, this);
        rvTodayTasks.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshTodayTasks();
    }

    @Override
    public void onTaskCompleted(Task task) {
        // Update task to completed in database
        task.completed = true;
        db.taskDao().update(task);

        // Refresh the task list
        refreshTodayTasks();

        // Immediately notify ProgressFragment to update
        notifyProgressFragment();
    }

    @Override
    public void onTaskUndo(Task task) {
        // Update task to not completed in database
        task.completed = false;
        db.taskDao().update(task);

        // Refresh the task list
        refreshTodayTasks();

        // Immediately notify ProgressFragment to update
        notifyProgressFragment();
    }

    private void refreshTodayTasks() {
        // Fetch updated tasks from DB
        List<Task> updatedTasks = getTodayTasks();
        todayTaskList.clear();
        todayTaskList.addAll(updatedTasks);
        adapter.updateTasks(todayTaskList);
    }

    // Add this public method for MainActivity to call
    public void refreshTasks() {
        refreshTodayTasks();
    }

    // NEW METHOD: Notify ProgressFragment to update immediately
    private void notifyProgressFragment() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refreshProgressFragment();
        }
    }

    private List<Task> getTodayTasks() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().getTime());

        // Fetch all tasks for today
        List<Task> allTasks = db.taskDao().getTasksByUserAndDate(userId, today);
        List<Task> tasks = new ArrayList<>();
        tasks.addAll(allTasks);
        return tasks;
    }
}