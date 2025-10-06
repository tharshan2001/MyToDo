package com.my.mytodo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.my.mytodo.R;
import com.my.mytodo.model.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> taskList;
    private TaskUpdateListener listener;

    public interface TaskUpdateListener {
        void onTaskUpdated(Task task);
        void onTaskDeleted(Task task);
        void onTaskUndo(Task task);
        void onTaskUpdate(Task task);
    }

    public TaskAdapter(Context context, List<Task> taskList, TaskUpdateListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDescription, tvDueDate, tvStatus;
        ImageView btnMarkCompleted, btnUndoTask;
        ImageButton btnDeleteTask, btnUpdateTask;

        public TaskViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            btnMarkCompleted = itemView.findViewById(R.id.btnMarkCompleted); // ImageView
            btnUndoTask = itemView.findViewById(R.id.btnUndoTask);           // ImageView

            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);       // ImageButton
            btnUpdateTask = itemView.findViewById(R.id.btnUpdateTask);       // ImageButton
        }
    }

    @Override
    public TaskViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TaskViewHolder holder, int position) {
        final Task task = taskList.get(position);
        final int pos = holder.getAdapterPosition();

        holder.tvTitle.setText(task.title);
        holder.tvCategory.setText(task.category);
        holder.tvDescription.setText(task.description);
        holder.tvDueDate.setText(task.dueDate);

        // Update status and button visibility
        if (task.completed) {
            holder.tvStatus.setText("Done");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded_done);
            holder.btnMarkCompleted.setVisibility(View.GONE);
            holder.btnUndoTask.setVisibility(View.VISIBLE);
        } else {
            holder.tvStatus.setText("To-do");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded_todo);
            holder.btnMarkCompleted.setVisibility(View.VISIBLE);
            holder.btnUndoTask.setVisibility(View.GONE);
        }

        // Mark task as completed
        holder.btnMarkCompleted.setOnClickListener(v -> {
            task.completed = true;
            notifyItemChanged(pos);
            if (listener != null) listener.onTaskUpdated(task);
        });

        // Undo completed task
        holder.btnUndoTask.setOnClickListener(v -> {
            task.completed = false;
            notifyItemChanged(pos);
            if (listener != null) listener.onTaskUndo(task);
        });

        // Delete task
        holder.btnDeleteTask.setOnClickListener(v -> {
            if (listener != null) listener.onTaskDeleted(task);
        });

        // Edit/update task
        holder.btnUpdateTask.setOnClickListener(v -> {
            if (listener != null) listener.onTaskUpdate(task);
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}
