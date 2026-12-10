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

public class CaseAdapter extends ListAdapter<Case, CaseAdapter.CaseViewHolder> {

    public interface OnCaseClickListener {
        void onCaseClick(Case item);
    }

    private final OnCaseClickListener listener;

    public static final DiffUtil.ItemCallback<Case> DIFF_CALLBACK = new DiffUtil.ItemCallback<Case>() {
        @Override
        public boolean areItemsTheSame(@NonNull Case oldItem, @NonNull Case newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Case oldItem, @NonNull Case newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getStatus().equals(newItem.getStatus())
                    && oldItem.getPriority().equals(newItem.getPriority());
        }
    };

    public CaseAdapter(OnCaseClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    // Constructor overload for backward compatibility
    public CaseAdapter(List<Case> cases, OnCaseClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        if (cases != null) {
            submitList(cases);
        }
    }

    public void setCases(List<Case> cases) {
        submitList(cases);
    }

    @NonNull
    @Override
    public CaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_case, parent, false);
        return new CaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CaseViewHolder holder, int position) {
        Case item = getItem(position);

        holder.caseNumber.setText(item.getCaseNumber());
        holder.caseTitle.setText(item.getTitle());
        holder.caseStatus.setText("Status: " + item.getStatus());
        holder.casePriority.setText("Priority: " + item.getPriority());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCaseClick(item);
            }
        });
    }

    static class CaseViewHolder extends RecyclerView.ViewHolder {

        TextView caseNumber;
        TextView caseTitle;
        TextView caseStatus;
        TextView casePriority;

        public CaseViewHolder(@NonNull View itemView) {
            super(itemView);
            caseNumber = itemView.findViewById(R.id.caseNumber);
            caseTitle = itemView.findViewById(R.id.caseTitle);
            caseStatus = itemView.findViewById(R.id.caseStatus);
            casePriority = itemView.findViewById(R.id.casePriority);
        }
    }
}
