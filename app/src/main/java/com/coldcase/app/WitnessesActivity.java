package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WitnessesActivity extends AppCompatActivity {

    private int caseId;

    private TextView caseTitle;
    private TextView emptyState;
    private RecyclerView recyclerView;

    private WitnessAdapter adapter;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_witnesses);

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        caseTitle = findViewById(R.id.witnessesCaseTitle);
        emptyState = findViewById(R.id.witnessesEmptyState);
        recyclerView = findViewById(R.id.witnessesRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WitnessAdapter(
                new ArrayList<>(),
                this::showWitnessOptions
        );

        recyclerView.setAdapter(adapter);

        findViewById(R.id.witnessesBackButton)
                .setOnClickListener(v -> finish());

        findViewById(R.id.addWitnessButton)
                .setOnClickListener(v -> openAddWitness());

        loadCaseTitle();
        loadWitnesses();
    }

    private void loadCaseTitle() {
        executor.execute(() -> {
            Case item = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .caseDao()
                    .getCaseById(caseId);

            runOnUiThread(() -> {
                if (item != null) {
                    caseTitle.setText(item.getTitle());
                }
            });
        });
    }

    private void loadWitnesses() {
        executor.execute(() -> {
            List<Witness> list = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .witnessDao()
                    .getWitnessesForCase(caseId);

            runOnUiThread(() -> {
                adapter.setWitnessList(list);

                boolean isEmpty = list == null || list.isEmpty();

                emptyState.setVisibility(
                        isEmpty ? TextView.VISIBLE : TextView.GONE
                );

                recyclerView.setVisibility(
                        isEmpty ? RecyclerView.GONE : RecyclerView.VISIBLE
                );
            });
        });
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
                        Intent intent = new Intent(
                                this,
                                AddWitnessActivity.class
                        );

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

                    executor.execute(() -> {
                        CaseDatabase.getDatabase(getApplicationContext())
                                .witnessDao()
                                .delete(witness);

                        runOnUiThread(() -> {
                            Toast.makeText(
                                    this,
                                    "Witness record deleted.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadWitnesses();
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1) {
            loadWitnesses();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
