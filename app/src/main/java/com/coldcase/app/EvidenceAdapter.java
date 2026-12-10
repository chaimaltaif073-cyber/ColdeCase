package com.coldcase.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EvidenceAdapter extends ListAdapter<Evidence, EvidenceAdapter.EvidenceViewHolder> {

    public interface OnEvidenceClickListener {
        void onEvidenceClick(Evidence evidence);
    }

    private final OnEvidenceClickListener listener;

    public static final DiffUtil.ItemCallback<Evidence> DIFF_CALLBACK = new DiffUtil.ItemCallback<Evidence>() {
        @Override
        public boolean areItemsTheSame(@NonNull Evidence oldItem, @NonNull Evidence newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Evidence oldItem, @NonNull Evidence newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getCategory().equals(newItem.getCategory());
        }
    };

    public EvidenceAdapter(OnEvidenceClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public EvidenceAdapter(List<Evidence> evidenceList, OnEvidenceClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        if (evidenceList != null) {
            submitList(evidenceList);
        }
    }

    public void setEvidenceList(List<Evidence> evidenceList) {
        submitList(evidenceList);
    }

    @NonNull
    @Override
    public EvidenceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_evidence, parent, false);
        return new EvidenceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EvidenceViewHolder holder, int position) {
        Evidence item = getItem(position);

        holder.title.setText(item.getTitle());
        holder.category.setText(item.getCategory());

        String location = item.getLocationFound();
        if (location == null || location.trim().isEmpty()) {
            location = "Location not specified";
        }
        holder.location.setText(location);

        String description = item.getDescription();
        if (description == null || description.trim().isEmpty()) {
            description = "No description";
        }
        holder.description.setText(description);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEvidenceClick(item);
            }
        });
    }

    static class EvidenceViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView category;
        TextView location;
        TextView description;

        public EvidenceViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.evidenceTitle);
            category = itemView.findViewById(R.id.evidenceCategory);
            location = itemView.findViewById(R.id.evidenceLocation);
            description = itemView.findViewById(R.id.evidenceDescription);
        }
    }
}
