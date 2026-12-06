package com.coldcase.app;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportAdapter
        extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(Report report);
    }

    private List<Report> reportList;
    private final OnReportClickListener listener;

    public ReportAdapter(
            List<Report> reportList,
            OnReportClickListener listener
    ) {
        this.reportList = reportList;
        this.listener = listener;
    }

    public void setReportList(List<Report> reportList) {
        this.reportList = reportList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);

        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReportViewHolder holder,
            int position
    ) {
        Report item = reportList.get(position);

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

    @Override
    public int getItemCount() {
        return reportList == null ? 0 : reportList.size();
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
