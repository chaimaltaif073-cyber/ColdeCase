package com.coldcase.app;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.List;

public class BoardTaskAdapter extends ListAdapter<BoardTask, BoardTaskAdapter.TaskViewHolder> {

    public interface TaskActions {
        void onChangeStatus(BoardTask task);
        void onDelete(BoardTask task);
    }

    private final TaskActions actions;

    public static final DiffUtil.ItemCallback<BoardTask> DIFF_CALLBACK = new DiffUtil.ItemCallback<BoardTask>() {
        @Override
        public boolean areItemsTheSame(@NonNull BoardTask oldItem, @NonNull BoardTask newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull BoardTask oldItem, @NonNull BoardTask newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getStatus().equals(newItem.getStatus())
                    && oldItem.getPriority().equals(newItem.getPriority());
        }
    };

    public BoardTaskAdapter(TaskActions actions) {
        super(DIFF_CALLBACK);
        this.actions = actions;
    }

    public void setTasks(List<BoardTask> newTasks) {
        submitList(newTasks);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_board_task, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        BoardTask task = getItem(position);

        holder.title.setText(task.getTitle());
        holder.description.setText(task.getDescription());

        String status = task.getStatus() == null ? "Pending" : task.getStatus();
        holder.status.setText(status.toUpperCase());

        String priority = task.getPriority() == null ? "Medium" : task.getPriority();
        holder.priority.setText(priority.toUpperCase() + " PRIORITY");

        String photoPath = task.getPhotoUri();
        if (photoPath != null && !photoPath.isEmpty()) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                holder.photo.setImageURI(Uri.fromFile(photoFile));
                holder.photo.setVisibility(View.VISIBLE);
            } else {
                holder.photo.setImageDrawable(null);
                holder.photo.setVisibility(View.GONE);
            }
        } else {
            holder.photo.setImageDrawable(null);
            holder.photo.setVisibility(View.GONE);
        }

        holder.changeStatusButton.setOnClickListener(v -> actions.onChangeStatus(task));
        holder.deleteButton.setOnClickListener(v -> actions.onDelete(task));
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        ImageView photo;
        TextView title;
        TextView description;
        TextView status;
        TextView priority;
        MaterialButton changeStatusButton;
        MaterialButton deleteButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            photo = itemView.findViewById(R.id.taskPhoto);
            title = itemView.findViewById(R.id.taskTitle);
            description = itemView.findViewById(R.id.taskDescription);
            status = itemView.findViewById(R.id.taskStatus);
            priority = itemView.findViewById(R.id.taskPriority);
            changeStatusButton = itemView.findViewById(R.id.changeTaskStatusButton);
            deleteButton = itemView.findViewById(R.id.deleteTaskButton);
        }
    }
}
