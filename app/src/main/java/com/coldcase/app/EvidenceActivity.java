package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivityEvidenceBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class EvidenceActivity extends BaseActivity {

    private ActivityEvidenceBinding binding;

    private int caseId;

    private EvidenceAdapter adapter;

    private EvidenceViewModel evidenceViewModel;
    private CaseViewModel caseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityEvidenceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ViewModels
        evidenceViewModel = new ViewModelProvider(this).get(EvidenceViewModel.class);
        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // RecyclerView
        binding.evidenceRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EvidenceAdapter(this::showEvidenceOptions);
        binding.evidenceRecyclerView.setAdapter(adapter);

        // Observe evidence list
        evidenceViewModel.getEvidenceListLiveData().observe(this, list -> {
            if (list == null) {
                list = new ArrayList<>();
            }

            adapter.submitList(new ArrayList<>(list));

            boolean isEmpty = list.isEmpty();

            binding.evidenceEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.evidenceRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Observe case information
        caseViewModel.getSingleCaseLiveData().observe(this, item -> {
            if (item != null) {
                binding.evidenceCaseTitle.setText(item.getTitle());
            }
        });

        // Buttons
        binding.evidenceBackButton.setOnClickListener(v -> finish());
        binding.addEvidenceButton.setOnClickListener(v -> openAddEvidence());

        loadData();
    }

    private void loadData() {
        caseViewModel.loadCaseById(caseId);
        evidenceViewModel.loadEvidenceByCase(caseId);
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
                        Intent intent = new Intent(this, AddEvidenceActivity.class);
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
                    evidenceViewModel.delete(evidence, () -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(this, "Evidence deleted.", Toast.LENGTH_SHORT).show();
                        loadData();
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1 && evidenceViewModel != null) {
            loadData();
        }
    }
}
