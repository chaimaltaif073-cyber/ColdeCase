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

import java.io.File;
import java.util.List;

public class SuspectAdapter extends ListAdapter<Suspect, SuspectAdapter.SuspectViewHolder> {

    public interface OnSuspectClickListener {
        void onSuspectClick(Suspect suspect);
    }

    private final OnSuspectClickListener listener;

    public static final DiffUtil.ItemCallback<Suspect> DIFF_CALLBACK = new DiffUtil.ItemCallback<Suspect>() {
        @Override
        public boolean areItemsTheSame(@NonNull Suspect oldItem, @NonNull Suspect newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Suspect oldItem, @NonNull Suspect newItem) {
            return oldItem.getName().equals(newItem.getName())
                    && oldItem.getStatus().equals(newItem.getStatus());
        }
    };

    public SuspectAdapter(OnSuspectClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public SuspectAdapter(List<Suspect> suspectList, OnSuspectClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        if (suspectList != null) {
            submitList(suspectList);
        }
    }

    public void setSuspectList(List<Suspect> suspectList) {
        submitList(suspectList);
    }

    @NonNull
    @Override
    public SuspectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suspect, parent, false);
        return new SuspectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuspectViewHolder holder, int position) {
        Suspect item = getItem(position);

        holder.name.setText(item.getName());

        String statusText = item.getStatus();
        if (statusText == null || statusText.trim().isEmpty()) {
            statusText = "UNKNOWN";
        }
        holder.status.setText(statusText.toUpperCase());

        int age = item.getAge();
        if (age > 0) {
            holder.age.setText("Age: " + age + " years old");
        } else {
            holder.age.setText("Age: Not specified");
        }

        String description = item.getDescription();
        if (description == null || description.trim().isEmpty()) {
            description = "No description provided.";
        }
        holder.description.setText(description);

        String imageUriStr = item.getImageUri();
        if (imageUriStr != null && !imageUriStr.trim().isEmpty()) {
            try {
                File file = new File(imageUriStr);
                if (file.exists()) {
                    holder.photo.setImageURI(Uri.fromFile(file));
                    holder.photo.setPadding(0, 0, 0, 0);
                    holder.photo.setImageTintList(null);
                } else {
                    holder.photo.setImageURI(Uri.parse(imageUriStr));
                    holder.photo.setPadding(0, 0, 0, 0);
                    holder.photo.setImageTintList(null);
                }
            } catch (Exception e) {
                holder.photo.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.photo.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSuspectClick(item);
            }
        });
    }

    static class SuspectViewHolder extends RecyclerView.ViewHolder {

        ImageView photo;
        TextView name;
        TextView status;
        TextView age;
        TextView description;

        public SuspectViewHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.suspectPhoto);
            name = itemView.findViewById(R.id.suspectName);
            status = itemView.findViewById(R.id.suspectStatus);
            age = itemView.findViewById(R.id.suspectAge);
            description = itemView.findViewById(R.id.suspectDescription);
        }
    }
}
