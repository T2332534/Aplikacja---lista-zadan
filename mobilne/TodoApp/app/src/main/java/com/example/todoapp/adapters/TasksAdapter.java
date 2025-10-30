package com.example.todoapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.todoapp.R;
import com.example.todoapp.models.Task;
import java.util.List;

public class TasksAdapter extends RecyclerView.Adapter<TasksAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskListener onTaskListener;

    public interface OnTaskListener {
        void onTaskChecked(int taskId, boolean isChecked);
        void onTaskDeleted(int taskId);
    }

    public TasksAdapter(List<Task> taskList, OnTaskListener onTaskListener) {
        this.taskList = taskList;
        this.onTaskListener = onTaskListener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateTasks(List<Task> newTasks) {
        this.taskList.clear();
        this.taskList.addAll(newTasks);
        notifyDataSetChanged();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private CheckBox checkBoxTask;
        private TextView tvTaskText;
        private ImageButton btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBoxTask = itemView.findViewById(R.id.checkBoxTask);
            tvTaskText = itemView.findViewById(R.id.tvTaskText);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Task task) {
            tvTaskText.setText(task.getText());
            checkBoxTask.setChecked(task.isDone());

            if (task.isDone()) {
                tvTaskText.setAlpha(0.6f);
                tvTaskText.setPaintFlags(tvTaskText.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                tvTaskText.setAlpha(1.0f);
                tvTaskText.setPaintFlags(tvTaskText.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            }

            checkBoxTask.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (onTaskListener != null) {
                        onTaskListener.onTaskChecked(task.getId(), isChecked);
                    }
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (onTaskListener != null) {
                    onTaskListener.onTaskDeleted(task.getId());
                }
            });
        }
    }
}