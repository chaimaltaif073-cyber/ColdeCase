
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

public class EvidenceActivity extends AppCompatActivity {

    private int caseId;

    private TextView caseTitle;
    private TextView emptyState;
    private RecyclerView recyclerView;

    private EvidenceAdapter adapter;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evidence);

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        caseTitle = findViewById(R.id.evidenceCaseTitle);
        emptyState = findViewById(R.id.evidenceEmptyState);
        recyclerView = findViewById(R.id.evidenceRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EvidenceAdapter(
                new ArrayList<>(),
                this::showEvidenceOptions
        );

        recyclerView.setAdapter(adapter);

        findViewById(R.id.evidenceBackButton)
                .setOnClickListener(v -> finish());

        findViewById(R.id.addEvidenceButton)
                .setOnClickListener(v -> openAddEvidence());

        loadCaseTitle();
        loadEvidence();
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

    private void loadEvidence() {
        executor.execute(() -> {
            List<Evidence> list = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .evidenceDao()
                    .getEvidenceForCase(caseId);

            runOnUiThread(() -> {
                adapter.setEvidenceList(list);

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

    private void openAddEvidence() {
        Intent intent = new Intent(this, AddEvidenceActivity.class);
        intent.putExtra("CASE_ID", caseId);
        startActivity(intent);
    }

    private void showEvidenceOptions(Evidence evidence) {

        String[] options = {
                "View / Edit",
                "Delete"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(evidence.getTitle())
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        Intent intent = new Intent(
                                this,
                                AddEvidenceActivity.class
                        );

                        intent.putExtra("CASE_ID", caseId);
                        intent.putExtra("EVIDENCE_ID", evidence.getId());

                        startActivity(intent);

                    } else if (which == 1) {
                        confirmDelete(evidence);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(Evidence evidence) {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete evidence")
                .setMessage("Do you really want to delete this evidence record?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {
                        CaseDatabase.getDatabase(getApplicationContext())
                                .evidenceDao()
                                .delete(evidence);

                        runOnUiThread(() -> {
                            Toast.makeText(
                                    this,
                                    "Evidence deleted.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadEvidence();
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1) {
            loadEvidence();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
