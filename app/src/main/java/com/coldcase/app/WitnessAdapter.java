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

public class WitnessAdapter extends ListAdapter<Witness, WitnessAdapter.WitnessViewHolder> {

    public interface OnWitnessClickListener {
        void onWitnessClick(Witness witness);
    }

    private final OnWitnessClickListener listener;

    public static final DiffUtil.ItemCallback<Witness> DIFF_CALLBACK = new DiffUtil.ItemCallback<Witness>() {
        @Override
        public boolean areItemsTheSame(@NonNull Witness oldItem, @NonNull Witness newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Witness oldItem, @NonNull Witness newItem) {
            return oldItem.getName().equals(newItem.getName())
                    && oldItem.getReliability().equals(newItem.getReliability());
        }
    };

    public WitnessAdapter(OnWitnessClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public WitnessAdapter(List<Witness> witnessList, OnWitnessClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        if (witnessList != null) {
            submitList(witnessList);
        }
    }

    public void setWitnessList(List<Witness> witnessList) {
        submitList(witnessList);
    }

    @NonNull
    @Override
    public WitnessViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_witness, parent, false);
        return new WitnessViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WitnessViewHolder holder, int position) {
        Witness item = getItem(position);

        holder.name.setText(item.getName());

        String reliability = item.getReliability();
        if (reliability == null || reliability.trim().isEmpty()) {
            reliability = "UNKNOWN";
        }
        holder.reliability.setText(reliability.toUpperCase() + " RELIABILITY");

        StringBuilder contactInfo = new StringBuilder();
        if (item.getContact() != null && !item.getContact().trim().isEmpty()) {
            contactInfo.append(item.getContact().trim());
        } else {
            contactInfo.append("No contact");
        }
        if (item.getAge() > 0) {
            contactInfo.append(" (Age ").append(item.getAge()).append(")");
        }
        holder.contact.setText(contactInfo.toString());

        String dateStr = item.getInterviewDate();
        if (dateStr == null || dateStr.trim().isEmpty()) {
            dateStr = "Date N/A";
        }
        holder.interviewDate.setText(dateStr);

        String statement = item.getStatement();
        if (statement == null || statement.trim().isEmpty()) {
            statement = "No statement recorded.";
        }
        holder.statement.setText(statement);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onWitnessClick(item);
            }
        });
    }

    static class WitnessViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        TextView reliability;
        TextView contact;
        TextView interviewDate;
        TextView statement;

        public WitnessViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.witnessName);
            reliability = itemView.findViewById(R.id.witnessReliability);
            contact = itemView.findViewById(R.id.witnessContact);
            interviewDate = itemView.findViewById(R.id.witnessInterviewDate);
            statement = itemView.findViewById(R.id.witnessStatement);
        }
    }
}
