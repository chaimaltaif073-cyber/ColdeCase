package com.coldcase.app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityNewCaseBinding;

public class NewCaseActivity extends BaseActivity {

    private ActivityNewCaseBinding binding;
    private CaseViewModel caseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNewCaseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        binding.cancelCaseButton.setOnClickListener(v -> finish());
        binding.saveCaseButton.setOnClickListener(v -> saveCase());
        binding.formBackButton.setOnClickListener(v -> finish());
    }

    private void saveCase() {
        String title = binding.inputTitle.getText().toString().trim();
        String category = binding.inputCategory.getText().toString().trim();
        String priority = binding.inputPriority.getText().toString().trim();
        String location = binding.inputLocation.getText().toString().trim();
        String description = binding.inputDescription.getText().toString().trim();

        if (title.isEmpty() || category.isEmpty() || priority.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please complete all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        String caseNumber = "CC-" + System.currentTimeMillis();

        Case newCase = new Case(
                caseNumber,
                title,
                category,
                "Active",
                priority,
                location,
                description,
                System.currentTimeMillis()
        );

        caseViewModel.insertCase(newCase, () -> {
            Toast.makeText(NewCaseActivity.this, "Case saved successfully.", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
    }
}
