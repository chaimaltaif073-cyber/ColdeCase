package com.coldcase.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WitnessAdapter
        extends RecyclerView.Adapter<WitnessAdapter.WitnessViewHolder> {

    public interface OnWitnessClickListener {
        void onWitnessClick(Witness witness);
    }

    private List<Witness> witnessList;
    private final OnWitnessClickListener listener;

    public WitnessAdapter(
            List<Witness> witnessList,
            OnWitnessClickListener listener
    ) {
        this.witnessList = witnessList;
        this.listener = listener;
    }

    public void setWitnessList(List<Witness> witnessList) {
        this.witnessList = witnessList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WitnessViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_witness, parent, false);

        return new WitnessViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull WitnessViewHolder holder,
            int position
    ) {
        Witness item = witnessList.get(position);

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

    @Override
    public int getItemCount() {
        return witnessList == null ? 0 : witnessList.size();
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
