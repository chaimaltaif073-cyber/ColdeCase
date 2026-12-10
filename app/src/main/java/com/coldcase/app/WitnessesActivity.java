package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivityWitnessesBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class WitnessesActivity extends BaseActivity {

    private ActivityWitnessesBinding binding;

    private int caseId;
    private WitnessAdapter adapter;

    private WitnessViewModel witnessViewModel;
    private CaseViewModel caseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityWitnessesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ViewModels
        witnessViewModel = new ViewModelProvider(this).get(WitnessViewModel.class);
        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // RecyclerView
        binding.witnessesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WitnessAdapter(this::showWitnessOptions);
        binding.witnessesRecyclerView.setAdapter(adapter);

        // Observe witnesses list
        witnessViewModel.getWitnessesListLiveData().observe(this, list -> {
            if (list == null) {
                list = new ArrayList<>();
            }

            adapter.submitList(new ArrayList<>(list));

            boolean isEmpty = list.isEmpty();

            binding.witnessesEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.witnessesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Observe case information
        caseViewModel.getSingleCaseLiveData().observe(this, item -> {
            if (item != null) {
                binding.witnessesCaseTitle.setText(item.getTitle());
            }
        });

        // Buttons
        binding.witnessesBackButton.setOnClickListener(v -> finish());
        binding.addWitnessButton.setOnClickListener(v -> openAddWitness());

        loadData();
    }

    private void loadData() {
        caseViewModel.loadCaseById(caseId);
        witnessViewModel.loadWitnessesByCase(caseId);
    }

    private void openAddWitness() {
        Intent intent = new Intent(this, AddWitnessActivity.class);
        intent.putExtra("CASE_ID", caseId);
        startActivity(intent);
    }

    private void showWitnessOptions(Witness witness) {
        String[] options = {
                "View Details & Statement",
                "Edit Witness",
                "Delete Witness"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(witness.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showWitnessDetailsDialog(witness);
                    } else if (which == 1) {
                        Intent intent = new Intent(this, AddWitnessActivity.class);
                        intent.putExtra("CASE_ID", caseId);
                        intent.putExtra("WITNESS_ID", witness.getId());
                        startActivity(intent);
                    } else if (which == 2) {
                        confirmDelete(witness);
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showWitnessDetailsDialog(Witness witness) {
        StringBuilder message = new StringBuilder();

        message.append("Full Name: ").append(witness.getName()).append("\n");

        if (witness.getAge() > 0) {
            message.append("Age: ").append(witness.getAge()).append("\n");
        }

        if (witness.getContact() != null && !witness.getContact().trim().isEmpty()) {
            message.append("Contact: ").append(witness.getContact()).append("\n");
        }

        if (witness.getReliability() != null && !witness.getReliability().trim().isEmpty()) {
            message.append("Reliability: ").append(witness.getReliability()).append("\n");
        }

        if (witness.getInterviewDate() != null && !witness.getInterviewDate().trim().isEmpty()) {
            message.append("Interview Date: ").append(witness.getInterviewDate()).append("\n");
        }

        message.append("\nSTATEMENT:\n");

        if (witness.getStatement() != null && !witness.getStatement().trim().isEmpty()) {
            message.append(witness.getStatement());
        } else {
            message.append("No statement provided.");
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Witness Record: " + witness.getName())
                .setMessage(message.toString())
                .setPositiveButton("Edit", (dialog, which) -> {
                    Intent intent = new Intent(this, AddWitnessActivity.class);
                    intent.putExtra("CASE_ID", caseId);
                    intent.putExtra("WITNESS_ID", witness.getId());
                    startActivity(intent);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void confirmDelete(Witness witness) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete witness")
                .setMessage("Do you really want to delete this witness record?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    witnessViewModel.delete(witness, () -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(this, "Witness record deleted.", Toast.LENGTH_SHORT).show();
                        loadData();
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1 && witnessViewModel != null) {
            loadData();
        }
    }
}
