// ProgressViewModel.java
package com.my.mytodo.AdModel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.my.mytodo.model.Task;
import com.my.mytodo.utils.AppDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressViewModel extends AndroidViewModel {
    private AppDatabase db;
    private LiveData<List<Task>> todayTasks;

    public ProgressViewModel(Application application) {
        super(application);
        db = AppDatabase.getInstance(application);
    }

    public LiveData<List<Task>> getTodayTasks(int userId) {
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        return db.taskDao().getTasksByUserAndDateLiveData(userId, todayDate);
    }
}