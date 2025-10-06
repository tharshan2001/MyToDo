package com.my.mytodo.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.my.mytodo.R;
import com.my.mytodo.fragments.ProfileFragment;
import com.my.mytodo.fragments.ProgressFragment;
import com.my.mytodo.fragments.TodayTasksFragment;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton fabAddTask;
    private ProgressFragment progressFragment;
    private TodayTasksFragment todayTasksFragment;
    private ProfileFragment profileFragment;

    private static final String PREFS_NAME = "mytodo_prefs";
    private static final String KEY_USER_ID = "user_id";
    private int userId;

    // Activity result launcher for AddTaskActivity
    private final ActivityResultLauncher<Intent> addTaskLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // Refresh all fragments when returning from AddTaskActivity
                refreshAllFragments();
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make sure the status bar is visible
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);

        // Set status bar color to blue
        getWindow().setStatusBarColor(getResources().getColor(R.color.lightBlue));

        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);
        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize and load fragments
        loadFragments();

        // FAB for adding a task
        fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(view ->
                addTaskLauncher.launch(new Intent(MainActivity.this, AddTaskActivity.class))
        );
    }

    private void loadFragments() {
        // Create new fragment instances
        todayTasksFragment = new TodayTasksFragment();
        progressFragment = new ProgressFragment();
        profileFragment = new ProfileFragment();

        // Load TodayTasksFragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, todayTasksFragment)
                .commit();

        // Load ProfileFragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.profile_container, profileFragment)
                .commit();

        // Load ProgressFragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.progress_fragment_container, progressFragment)
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh fragments when activity resumes (when coming back from other screens)
        refreshAllFragments();
    }

    private void refreshAllFragments() {
        // Refresh ProgressFragment using public method
        if (progressFragment != null && progressFragment.isAdded()) {
            progressFragment.updateProgress();
        }

        // Refresh TodayTasksFragment using public method
        if (todayTasksFragment != null && todayTasksFragment.isAdded()) {
            todayTasksFragment.refreshTasks();
        }

        // If you have refresh method in ProfileFragment, add it here too
        /*
        if (profileFragment != null && profileFragment.isAdded()) {
            profileFragment.refreshData();
        }
        */
    }

    // Public method to refresh fragments from other parts of the app
    public void refreshFragments() {
        refreshAllFragments();
    }



    // Method to refresh only progress fragment
    public void refreshProgressFragment() {
        if (progressFragment != null && progressFragment.isAdded()) {
            progressFragment.updateProgress();
        }
    }
}