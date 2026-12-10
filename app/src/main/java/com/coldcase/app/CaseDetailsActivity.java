package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityCaseDetailsBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CaseDetailsActivity extends BaseActivity {

    private ActivityCaseDetailsBinding binding;
    private CaseViewModel caseViewModel;

    private int caseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCaseDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        caseViewModel.getSingleCaseLiveData().observe(this, item -> {
            if (item == null) {
                Toast.makeText(this, "Case not found.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            binding.detailCaseNumber.setText(item.getCaseNumber());
            binding.detailCaseTitle.setText(item.getTitle());
            binding.detailCategory.setText(item.getCategory());
            binding.detailStatus.setText(item.getStatus());
            binding.detailPriority.setText(item.getPriority());
            binding.detailLocation.setText(item.getLocation());

            String description = item.getDescription();
            if (description == null || description.trim().isEmpty()) {
                description = "No description provided.";
            }
            binding.detailDescription.setText(description);

            String date = new SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
                    .format(new Date(item.getCreatedAt()));

            binding.detailCreatedAt.setText(date);
        });

        // Navigation listeners
        binding.detailsBackButton.setOnClickListener(v -> finish());

        binding.editCaseButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaseDetailsActivity.this, EditCaseActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        binding.openInvestigationBoardButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaseDetailsActivity.this, InvestigationBoardActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        binding.openEvidenceButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaseDetailsActivity.this, EvidenceActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        binding.openSuspectsButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaseDetailsActivity.this, SuspectsActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        binding.openWitnessesButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaseDetailsActivity.this, WitnessesActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        binding.openReportsButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaseDetailsActivity.this, ReportsActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        loadCaseDetails();
    }

    private void loadCaseDetails() {
        caseViewModel.loadCaseById(caseId);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (caseId != -1) {
            loadCaseDetails();
        }
    }
}
