package com.coldcase.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EvidenceAdapter
        extends RecyclerView.Adapter<EvidenceAdapter.EvidenceViewHolder> {

    public interface OnEvidenceClickListener {
        void onEvidenceClick(Evidence evidence);
    }

    private List<Evidence> evidenceList;
    private final OnEvidenceClickListener listener;

    public EvidenceAdapter(
            List<Evidence> evidenceList,
            OnEvidenceClickListener listener
    ) {
        this.evidenceList = evidenceList;
        this.listener = listener;
    }

    public void setEvidenceList(List<Evidence> evidenceList) {
        this.evidenceList = evidenceList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EvidenceViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_evidence, parent, false);

        return new EvidenceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull EvidenceViewHolder holder,
            int position
    ) {
        Evidence item = evidenceList.get(position);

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

    @Override
    public int getItemCount() {
        return evidenceList == null ? 0 : evidenceList.size();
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
