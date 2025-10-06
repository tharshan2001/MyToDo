package com.my.mytodo.adapters;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.my.mytodo.R;
import com.my.mytodo.model.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TodayTaskAdapter extends RecyclerView.Adapter<TodayTaskAdapter.TodayTaskViewHolder> {

    private Context context;
    private List<Task> taskList;
    private TaskCompleteListener listener;

    public interface TaskCompleteListener {
        void onTaskCompleted(Task task);
        void onTaskUndo(Task task);
    }

    public TodayTaskAdapter(Context context, List<Task> taskList, TaskCompleteListener listener) {
        this.context = context;
        this.listener = listener;
        this.taskList = sortTasks(taskList);
    }

    // Sort: To-do tasks first, then completed
    private List<Task> sortTasks(List<Task> tasks) {
        List<Task> sorted = new ArrayList<>(tasks);
        Collections.sort(sorted, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                if (t1.completed == t2.completed) return 0;
                return t1.completed ? 1 : -1; // To-do first
            }
        });
        return sorted;
    }

    public static class TodayTaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDueDate, tvStatus;
        ImageView btnCompleteUndo;

        public TodayTaskViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnCompleteUndo = itemView.findViewById(R.id.btnCompleteUndo);
        }
    }

    @Override
    public TodayTaskViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_today_task, parent, false);
        return new TodayTaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TodayTaskViewHolder holder, int position) {
        final Task task = taskList.get(position);

        holder.tvTitle.setText(task.title);
        holder.tvDescription.setText(task.description);
        holder.tvDueDate.setText(task.dueDate);

        // Status display
        if (task.completed) {
            holder.tvStatus.setText("Done");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded_done);
            holder.btnCompleteUndo.setImageResource(R.drawable.ic_undo);
        } else {
            holder.tvStatus.setText("To-do");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded_todo);
            holder.btnCompleteUndo.setImageResource(R.drawable.ic_complete);
        }

        // Button click with animation
        holder.btnCompleteUndo.setOnClickListener(v -> {
            // Button press animation
            v.animate()
                    .scaleX(0.8f).scaleY(0.8f)
                    .setDuration(100)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                    .start();

            // Animate status fade
            ObjectAnimator fade = ObjectAnimator.ofFloat(holder.tvStatus, "alpha", 0f, 1f);
            fade.setDuration(300);
            fade.start();

            // Update UI immediately for better user experience
            if (task.completed) {
                // Changing from Done to To-do
                holder.tvStatus.setText("To-do");
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded_todo);
                holder.btnCompleteUndo.setImageResource(R.drawable.ic_complete);
            } else {
                // Changing from To-do to Done
                holder.tvStatus.setText("Done");
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded_done);
                holder.btnCompleteUndo.setImageResource(R.drawable.ic_undo);
            }

            // Call listener to update database and refresh progress
            if (task.completed) {
                if (listener != null) listener.onTaskUndo(task);
            } else {
                if (listener != null) listener.onTaskCompleted(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // Refresh adapter with new list and sort
    public void updateTasks(List<Task> tasks) {
        taskList.clear();
        taskList.addAll(sortTasks(tasks));
        notifyDataSetChanged();
    }
}