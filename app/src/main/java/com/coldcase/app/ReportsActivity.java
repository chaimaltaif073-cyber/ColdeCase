package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivityReportsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class ReportsActivity extends BaseActivity {

    private ActivityReportsBinding binding;

    private int caseId;
    private Case currentCase;
    private ReportAdapter adapter;

    private ReportViewModel reportViewModel;
    private CaseViewModel caseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityReportsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ViewModels
        reportViewModel = new ViewModelProvider(this).get(ReportViewModel.class);
        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // RecyclerView
        binding.reportsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ReportAdapter(this::showReportOptions);
        binding.reportsRecyclerView.setAdapter(adapter);

        // Observe reports list
        reportViewModel.getReportsListLiveData().observe(this, list -> {
            if (list == null) {
                list = new ArrayList<>();
            }

            adapter.submitList(new ArrayList<>(list));

            boolean isEmpty = list.isEmpty();

            binding.reportsEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.reportsRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Observe case information
        caseViewModel.getSingleCaseLiveData().observe(this, item -> {
            if (item != null) {
                currentCase = item;
                binding.reportsCaseTitle.setText(item.getTitle());
            }
        });

        // Buttons
        binding.reportsBackButton.setOnClickListener(v -> finish());
        binding.addReportButton.setOnClickListener(v -> openAddReport());

        loadData();
    }

    private void loadData() {
        caseViewModel.loadCaseById(caseId);
        reportViewModel.loadReportsByCase(caseId);
    }

    private void openAddReport() {
        Intent intent = new Intent(this, AddReportActivity.class);
        intent.putExtra("CASE_ID", caseId);
        startActivity(intent);
    }

    private void showReportOptions(Report report) {
        String[] options = {
                "View Full Report",
                "Share Report Summary (ACTION_SEND)",
                "Export PDF (Charts & Stats)",
                "Edit Report",
                "Delete Report"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(report.getTitle())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showReportDetailsDialog(report);
                    } else if (which == 1) {
                        shareReportSummary(report);
                    } else if (which == 2) {
                        exportPdfWithStats(report);
                    } else if (which == 3) {
                        Intent intent = new Intent(this, AddReportActivity.class);
                        intent.putExtra("CASE_ID", caseId);
                        intent.putExtra("REPORT_ID", report.getId());
                        startActivity(intent);
                    } else if (which == 4) {
                        confirmDelete(report);
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void shareReportSummary(Report report) {
        StringBuilder sb = new StringBuilder();
        sb.append("COLDCASE INVESTIGATION REPORT SUMMARY\n\n");
        sb.append("Case: ").append(currentCase != null ? currentCase.getTitle() : "N/A").append("\n");
        sb.append("Report: ").append(report.getTitle()).append("\n");
        sb.append("Investigator: ").append(report.getInvestigator()).append("\n");
        sb.append("Type: ").append(report.getReportType()).append("\n");
        sb.append("Date: ").append(report.getDate()).append("\n");
        sb.append("Status: ").append(report.getStatus()).append("\n\n");
        sb.append("FINDINGS & CONTENT:\n").append(report.getContent());

        // Implicit Intent DEMONSTRATION 1: ACTION_SEND (Share text summary via email / apps)
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "ColdCase Report: " + report.getTitle());
        sendIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share Investigation Report");
        try {
            startActivity(shareIntent);
        } catch (Exception e) {
            Toast.makeText(this, "No sharing app available.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showReportDetailsDialog(Report report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Title: ").append(report.getTitle()).append("\n");
        sb.append("Investigator: ").append(report.getInvestigator()).append("\n");
        sb.append("Type: ").append(report.getReportType()).append("\n");
        sb.append("Date: ").append(report.getDate()).append("\n");
        sb.append("Status: ").append(report.getStatus()).append("\n\n");
        sb.append("SUMMARY & FINDINGS:\n").append(report.getContent());

        new MaterialAlertDialogBuilder(this)
                .setTitle(report.getTitle())
                .setMessage(sb.toString())
                .setPositiveButton("Export PDF", (dialog, which) -> exportPdfWithStats(report))
                .setNeutralButton("Share", (dialog, which) -> shareReportSummary(report))
                .setNegativeButton("Close", null)
                .show();
    }

    private void exportPdfWithStats(Report report) {
        new Thread(() -> {
            CaseDatabase db = CaseDatabase.getDatabase(getApplicationContext());

            int evidenceCount = db.evidenceDao().getEvidenceCount(caseId);
            int suspectCount = db.suspectDao().getSuspectCount(caseId);
            int witnessCount = db.witnessDao().getWitnessCount(caseId);
            int taskCount = db.boardTaskDao().getTaskCount(caseId);

            runOnUiThread(() -> {
                PdfExporter.exportReportToPdf(
                        ReportsActivity.this,
                        currentCase,
                        report,
                        evidenceCount,
                        suspectCount,
                        witnessCount,
                        taskCount
                );
            });
        }).start();
    }

    private void confirmDelete(Report report) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Report")
                .setMessage("Do you really want to delete this report?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    reportViewModel.delete(report, () -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(this, "Report deleted.", Toast.LENGTH_SHORT).show();
                        loadData();
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1 && reportViewModel != null) {
            loadData();
        }
    }
}
