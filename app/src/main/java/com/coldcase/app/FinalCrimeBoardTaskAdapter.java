
package com.coldcase.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FinalCrimeBoardTaskAdapter
        extends RecyclerView.Adapter<FinalCrimeBoardTaskAdapter.TaskViewHolder> {

    private final List<BoardTask> tasks = new ArrayList<>();

    public void setTasks(List<BoardTask> newTasks) {

        tasks.clear();

        if (newTasks != null) {
            tasks.addAll(newTasks);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cork_note, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TaskViewHolder holder,
            int position
    ) {

        BoardTask task = tasks.get(position);

        holder.title.setText(
                task.getTitle() == null
                        ? "Untitled task"
                        : task.getTitle()
        );

        holder.description.setText(
                task.getDescription() == null
                        ? ""
                        : task.getDescription()
        );

        String status = task.getStatus() == null
                ? "Pending"
                : task.getStatus();

        holder.status.setText(
                status.toUpperCase(Locale.ROOT)
        );
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView description;
        TextView status;

        TaskViewHolder(@NonNull View itemView) {

            super(itemView);

            title = itemView.findViewById(R.id.finalTaskTitle);
            description = itemView.findViewById(R.id.finalTaskDescription);
            status = itemView.findViewById(R.id.finalTaskStatus);
        }
    }
}
