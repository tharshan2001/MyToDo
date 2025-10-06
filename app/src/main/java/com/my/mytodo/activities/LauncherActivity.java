package com.my.mytodo.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.my.mytodo.utils.AppDatabase;
import com.my.mytodo.model.User;

import java.util.List;

public class LauncherActivity extends AppCompatActivity {

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getInstance(this);

        List<User> users = db.userDao().getAllUsers();

        if (users.isEmpty()) {
            // First-time launch → show registration
            startActivity(new Intent(this, RegisterActivity.class));
        } else {
            // Users exist → always show login
            startActivity(new Intent(this, LoginActivity.class));
        }

        finish(); // close launcher
    }
}
