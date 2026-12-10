package com.coldcase.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityAddReportBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddReportActivity extends BaseActivity {

    private ActivityAddReportBinding binding;

    private int caseId;
    private int reportId = -1;

    private Report existingReport;
    private ReportViewModel reportViewModel;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddReportBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        reportId = getIntent().getIntExtra("REPORT_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        reportViewModel = new ViewModelProvider(this).get(ReportViewModel.class);

        String[] types = {
                "Progress Report",
                "Incident Report",
                "Final Summary",
                "Forensic Analysis"
        };
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.reportTypeSpinner.setAdapter(typeAdapter);

        String[] statuses = {"Draft", "Submitted", "Reviewed"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.reportStatusSpinner.setAdapter(statusAdapter);

        if (reportId == -1) {
            SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
            String agentMatricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "AGENT");
            binding.reportInvestigatorInput.setText("Detective " + agentMatricule);

            String todayDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            binding.reportDateInput.setText(todayDate);
        }

        binding.addReportBackButton.setOnClickListener(v -> finish());
        binding.saveReportButton.setOnClickListener(v -> saveReport());

        if (reportId != -1) {
            loadReportForEditing();
        }
    }

    private void loadReportForEditing() {
        executor.execute(() -> {
            existingReport = CaseDatabase.getDatabase(getApplicationContext())
                    .reportDao()
                    .getReportById(reportId);

            runOnUiThread(() -> {
                if (existingReport == null) {
                    Toast.makeText(this, "Report not found.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                binding.reportTitleInput.setText(existingReport.getTitle());
                binding.reportInvestigatorInput.setText(existingReport.getInvestigator());
                binding.reportDateInput.setText(existingReport.getDate());
                binding.reportContentInput.setText(existingReport.getContent());

                String[] types = {
                        "Progress Report",
                        "Incident Report",
                        "Final Summary",
                        "Forensic Analysis"
                };
                for (int i = 0; i < types.length; i++) {
                    if (types[i].equalsIgnoreCase(existingReport.getReportType())) {
                        binding.reportTypeSpinner.setSelection(i);
                        break;
                    }
                }

                String[] statuses = {"Draft", "Submitted", "Reviewed"};
                for (int i = 0; i < statuses.length; i++) {
                    if (statuses[i].equalsIgnoreCase(existingReport.getStatus())) {
                        binding.reportStatusSpinner.setSelection(i);
                        break;
                    }
                }

                binding.addReportHeading.setText("EDIT REPORT");
            });
        });
    }

    private void saveReport() {
        String title = binding.reportTitleInput.getText().toString().trim();
        String investigator = binding.reportInvestigatorInput.getText().toString().trim();
        String type = binding.reportTypeSpinner.getSelectedItem().toString();
        String status = binding.reportStatusSpinner.getSelectedItem().toString();
        String date = binding.reportDateInput.getText().toString().trim();
        String content = binding.reportContentInput.getText().toString().trim();

        if (title.isEmpty()) {
            binding.reportTitleInput.setError("Enter report title.");
            binding.reportTitleInput.requestFocus();
            return;
        }

        if (investigator.isEmpty()) {
            binding.reportInvestigatorInput.setError("Enter investigator name.");
            binding.reportInvestigatorInput.requestFocus();
            return;
        }

        if (content.isEmpty()) {
            binding.reportContentInput.setError("Enter report content.");
            binding.reportContentInput.requestFocus();
            return;
        }

        if (reportId == -1) {
            Report report = new Report(
                    caseId, title, investigator, type, date, content, status, System.currentTimeMillis()
            );

            reportViewModel.insert(report, () -> {
                Toast.makeText(this, "Report created successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            existingReport.setTitle(title);
            existingReport.setInvestigator(investigator);
            existingReport.setReportType(type);
            existingReport.setStatus(status);
            existingReport.setDate(date);
            existingReport.setContent(content);

            reportViewModel.update(existingReport, () -> {
                Toast.makeText(this, "Report updated successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
