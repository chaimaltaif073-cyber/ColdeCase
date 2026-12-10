package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivitySuspectsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class SuspectsActivity extends BaseActivity {

    private ActivitySuspectsBinding binding;

    private int caseId;
    private SuspectAdapter adapter;

    private SuspectViewModel suspectViewModel;
    private CaseViewModel caseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySuspectsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ViewModels
        suspectViewModel = new ViewModelProvider(this).get(SuspectViewModel.class);
        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // RecyclerView
        binding.suspectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SuspectAdapter(this::showSuspectOptions);
        binding.suspectsRecyclerView.setAdapter(adapter);

        // Observe suspects list
        suspectViewModel.getSuspectsListLiveData().observe(this, list -> {
            if (list == null) {
                list = new ArrayList<>();
            }

            adapter.submitList(new ArrayList<>(list));

            boolean isEmpty = list.isEmpty();

            binding.suspectsEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.suspectsRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Observe case information
        caseViewModel.getSingleCaseLiveData().observe(this, item -> {
            if (item != null) {
                binding.suspectsCaseTitle.setText(item.getTitle());
            }
        });

        // Buttons
        binding.suspectsBackButton.setOnClickListener(v -> finish());
        binding.addSuspectButton.setOnClickListener(v -> openAddSuspect());

        loadData();
    }

    private void loadData() {
        caseViewModel.loadCaseById(caseId);
        suspectViewModel.loadSuspectsByCase(caseId);
    }

    private void openAddSuspect() {
        Intent intent = new Intent(this, AddSuspectActivity.class);
        intent.putExtra("CASE_ID", caseId);
        startActivity(intent);
    }

    private void showSuspectOptions(Suspect suspect) {
        String[] options = {
                "View / Edit",
                "Delete"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(suspect.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(this, AddSuspectActivity.class);
                        intent.putExtra("CASE_ID", caseId);
                        intent.putExtra("SUSPECT_ID", suspect.getId());
                        startActivity(intent);
                    } else if (which == 1) {
                        confirmDelete(suspect);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(Suspect suspect) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete suspect")
                .setMessage("Do you really want to delete this suspect record?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    suspectViewModel.delete(suspect, () -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(this, "Suspect deleted.", Toast.LENGTH_SHORT).show();
                        loadData();
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1 && suspectViewModel != null) {
            loadData();
        }
    }
}
