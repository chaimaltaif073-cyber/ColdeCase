package com.coldcase.app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityEditCaseBinding;

public class EditCaseActivity extends BaseActivity {

    private ActivityEditCaseBinding binding;
    private CaseViewModel caseViewModel;

    private int caseId;
    private Case currentCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditCaseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        binding.editBackButton.setOnClickListener(v -> finish());
        binding.cancelEditButton.setOnClickListener(v -> finish());
        binding.updateCaseButton.setOnClickListener(v -> updateCase());

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        caseViewModel.getSingleCaseLiveData().observe(this, caseItem -> {
            if (caseItem != null) {
                currentCase = caseItem;
                binding.editTitle.setText(currentCase.getTitle());
                binding.editCategory.setText(currentCase.getCategory());
                binding.editStatus.setText(currentCase.getStatus());
                binding.editPriority.setText(currentCase.getPriority());
                binding.editLocation.setText(currentCase.getLocation());
                binding.editDescription.setText(currentCase.getDescription());
            }
        });

        caseViewModel.loadCaseById(caseId);
    }

    private void updateCase() {
        if (currentCase == null) return;

        String title = binding.editTitle.getText().toString().trim();
        String category = binding.editCategory.getText().toString().trim();
        String status = binding.editStatus.getText().toString().trim();
        String priority = binding.editPriority.getText().toString().trim();
        String location = binding.editLocation.getText().toString().trim();
        String description = binding.editDescription.getText().toString().trim();

        if (title.isEmpty() || category.isEmpty() || status.isEmpty() || priority.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please complete all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        currentCase.setTitle(title);
        currentCase.setCategory(category);
        currentCase.setStatus(status);
        currentCase.setPriority(priority);
        currentCase.setLocation(location);
        currentCase.setDescription(description);

        caseViewModel.updateCase(currentCase, () -> {
            Toast.makeText(this, "Case updated successfully.", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
    }
}
