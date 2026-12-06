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

public class ReportsActivity extends AppCompatActivity {

    private int caseId;
    private Case currentCase;

    private TextView caseTitle;
    private TextView emptyState;
    private RecyclerView recyclerView;

    private ReportAdapter adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        caseTitle = findViewById(R.id.reportsCaseTitle);
        emptyState = findViewById(R.id.reportsEmptyState);
        recyclerView = findViewById(R.id.reportsRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ReportAdapter(
                new ArrayList<>(),
                this::showReportOptions
        );

        recyclerView.setAdapter(adapter);

        findViewById(R.id.reportsBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.addReportButton).setOnClickListener(v -> openAddReport());

        loadCaseDetails();
        loadReports();
    }

    private void loadCaseDetails() {
        executor.execute(() -> {
            currentCase = CaseDatabase.getDatabase(getApplicationContext())
                    .caseDao()
                    .getCaseById(caseId);

            runOnUiThread(() -> {
                if (currentCase != null) {
                    caseTitle.setText(currentCase.getTitle());
                }
            });
        });
    }

    private void loadReports() {
        executor.execute(() -> {
            List<Report> list = CaseDatabase.getDatabase(getApplicationContext())
                    .reportDao()
                    .getReportsForCase(caseId);

            runOnUiThread(() -> {
                adapter.setReportList(list);

                boolean isEmpty = list == null || list.isEmpty();
                emptyState.setVisibility(isEmpty ? TextView.VISIBLE : TextView.GONE);
                recyclerView.setVisibility(isEmpty ? RecyclerView.GONE : RecyclerView.VISIBLE);
            });
        });
    }

    private void openAddReport() {
        Intent intent = new Intent(this, AddReportActivity.class);
        intent.putExtra("CASE_ID", caseId);
        startActivity(intent);
    }

    private void showReportOptions(Report report) {
        String[] options = {
                "View Full Report",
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
                        exportPdfWithStats(report);
                    } else if (which == 2) {
                        Intent intent = new Intent(this, AddReportActivity.class);
                        intent.putExtra("CASE_ID", caseId);
                        intent.putExtra("REPORT_ID", report.getId());
                        startActivity(intent);
                    } else if (which == 3) {
                        confirmDelete(report);
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showReportDetailsDialog(Report report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Titre: ").append(report.getTitle()).append("\n");
        sb.append("Enquêteur: ").append(report.getInvestigator()).append("\n");
        sb.append("Type: ").append(report.getReportType()).append("\n");
        sb.append("Date: ").append(report.getDate()).append("\n");
        sb.append("Statut: ").append(report.getStatus()).append("\n\n");
        sb.append("RÉSUMÉ & DÉTAILS:\n").append(report.getContent());

        new MaterialAlertDialogBuilder(this)
                .setTitle(report.getTitle())
                .setMessage(sb.toString())
                .setPositiveButton("Exporter PDF", (dialog, which) -> exportPdfWithStats(report))
                .setNegativeButton("Fermer", null)
                .show();
    }

    private void exportPdfWithStats(Report report) {
        executor.execute(() -> {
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
        });
    }

    private void confirmDelete(Report report) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Report")
                .setMessage("Do you really want to delete this report?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    executor.execute(() -> {
                        CaseDatabase.getDatabase(getApplicationContext())
                                .reportDao()
                                .delete(report);

                        runOnUiThread(() -> {
                            Toast.makeText(this, "Report deleted.", Toast.LENGTH_SHORT).show();
                            loadReports();
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (caseId != -1) {
            loadReports();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
