package com.coldcase.app;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportAdapter extends ListAdapter<Report, ReportAdapter.ReportViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(Report report);
    }

    private final OnReportClickListener listener;

    public static final DiffUtil.ItemCallback<Report> DIFF_CALLBACK = new DiffUtil.ItemCallback<Report>() {
        @Override
        public boolean areItemsTheSame(@NonNull Report oldItem, @NonNull Report newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Report oldItem, @NonNull Report newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getStatus().equals(newItem.getStatus());
        }
    };

    public ReportAdapter(OnReportClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public ReportAdapter(List<Report> reportList, OnReportClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        if (reportList != null) {
            submitList(reportList);
        }
    }

    public void setReportList(List<Report> reportList) {
        submitList(reportList);
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Report item = getItem(position);

        holder.title.setText(item.getTitle());

        String status = item.getStatus();
        if (status == null || status.trim().isEmpty()) {
            status = "DRAFT";
        }
        holder.status.setText(status.toUpperCase());

        if ("SUBMITTED".equalsIgnoreCase(status)) {
            holder.status.setBackgroundColor(Color.parseColor("#8D3544"));
        } else if ("REVIEWED".equalsIgnoreCase(status)) {
            holder.status.setBackgroundColor(Color.parseColor("#296245"));
        } else {
            holder.status.setBackgroundColor(Color.parseColor("#355282"));
        }

        StringBuilder meta = new StringBuilder();
        if (item.getReportType() != null && !item.getReportType().trim().isEmpty()) {
            meta.append(item.getReportType().trim());
        } else {
            meta.append("Report");
        }

        if (item.getInvestigator() != null && !item.getInvestigator().trim().isEmpty()) {
            meta.append("  •  ").append(item.getInvestigator().trim());
        }

        holder.meta.setText(meta.toString());

        String dateStr = item.getDate();
        if (dateStr == null || dateStr.trim().isEmpty()) {
            dateStr = "Date N/A";
        }
        holder.date.setText(dateStr);

        String content = item.getContent();
        if (content == null || content.trim().isEmpty()) {
            content = "No content provided.";
        }
        holder.content.setText(content);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReportClick(item);
            }
        });
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView status;
        TextView meta;
        TextView date;
        TextView content;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.reportTitle);
            status = itemView.findViewById(R.id.reportStatus);
            meta = itemView.findViewById(R.id.reportMeta);
            date = itemView.findViewById(R.id.reportDate);
            content = itemView.findViewById(R.id.reportContent);
        }
    }
}
