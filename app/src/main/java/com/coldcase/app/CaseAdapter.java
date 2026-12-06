package com.coldcase.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CaseAdapter extends RecyclerView.Adapter<CaseAdapter.CaseViewHolder> {

    public interface OnCaseClickListener {
        void onCaseClick(Case item);
    }

    private List<Case> cases;
    private final OnCaseClickListener listener;

    public CaseAdapter(
            List<Case> cases,
            OnCaseClickListener listener
    ) {
        this.cases = cases;
        this.listener = listener;
    }

    public void setCases(List<Case> cases) {
        this.cases = cases;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CaseViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_case, parent, false);

        return new CaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CaseViewHolder holder,
            int position
    ) {
        Case item = cases.get(position);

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

    @Override
    public int getItemCount() {
        return cases == null ? 0 : cases.size();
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
