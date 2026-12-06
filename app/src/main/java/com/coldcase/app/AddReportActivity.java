package com.coldcase.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddReportActivity extends AppCompatActivity {

    private EditText titleInput;
    private EditText investigatorInput;
    private Spinner reportTypeSpinner;
    private Spinner reportStatusSpinner;
    private EditText dateInput;
    private EditText contentInput;

    private int caseId;
    private int reportId = -1;

    private Report existingReport;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_report);

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        reportId = getIntent().getIntExtra("REPORT_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleInput = findViewById(R.id.reportTitleInput);
        investigatorInput = findViewById(R.id.reportInvestigatorInput);
        reportTypeSpinner = findViewById(R.id.reportTypeSpinner);
        reportStatusSpinner = findViewById(R.id.reportStatusSpinner);
        dateInput = findViewById(R.id.reportDateInput);
        contentInput = findViewById(R.id.reportContentInput);

        String[] types = {
                "Progress Report",
                "Incident Report",
                "Final Summary",
                "Forensic Analysis"
        };

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reportTypeSpinner.setAdapter(typeAdapter);

        String[] statuses = {
                "Draft",
                "Submitted",
                "Reviewed"
        };

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reportStatusSpinner.setAdapter(statusAdapter);

        // Autofill default investigator name/matricule and date for new reports
        if (reportId == -1) {
            SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
            String agentMatricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "AGENT");
            investigatorInput.setText("Detective " + agentMatricule);

            String todayDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            dateInput.setText(todayDate);
        }

        findViewById(R.id.addReportBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.saveReportButton).setOnClickListener(v -> saveReport());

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

                titleInput.setText(existingReport.getTitle());
                investigatorInput.setText(existingReport.getInvestigator());
                dateInput.setText(existingReport.getDate());
                contentInput.setText(existingReport.getContent());

                String[] types = {
                        "Progress Report",
                        "Incident Report",
                        "Final Summary",
                        "Forensic Analysis"
                };
                for (int i = 0; i < types.length; i++) {
                    if (types[i].equalsIgnoreCase(existingReport.getReportType())) {
                        reportTypeSpinner.setSelection(i);
                        break;
                    }
                }

                String[] statuses = {"Draft", "Submitted", "Reviewed"};
                for (int i = 0; i < statuses.length; i++) {
                    if (statuses[i].equalsIgnoreCase(existingReport.getStatus())) {
                        reportStatusSpinner.setSelection(i);
                        break;
                    }
                }

                TextView heading = findViewById(R.id.addReportHeading);
                heading.setText("EDIT REPORT");
            });
        });
    }

    private void saveReport() {
        String title = titleInput.getText().toString().trim();
        String investigator = investigatorInput.getText().toString().trim();
        String type = reportTypeSpinner.getSelectedItem().toString();
        String status = reportStatusSpinner.getSelectedItem().toString();
        String date = dateInput.getText().toString().trim();
        String content = contentInput.getText().toString().trim();

        if (title.isEmpty()) {
            titleInput.setError("Enter report title.");
            titleInput.requestFocus();
            return;
        }

        if (investigator.isEmpty()) {
            investigatorInput.setError("Enter investigator name.");
            investigatorInput.requestFocus();
            return;
        }

        if (content.isEmpty()) {
            contentInput.setError("Enter report content.");
            contentInput.requestFocus();
            return;
        }

        executor.execute(() -> {
            ReportDao dao = CaseDatabase.getDatabase(getApplicationContext()).reportDao();

            if (reportId == -1) {
                Report report = new Report(
                        caseId,
                        title,
                        investigator,
                        type,
                        date,
                        content,
                        status,
                        System.currentTimeMillis()
                );
                dao.insert(report);
            } else {
                existingReport.setTitle(title);
                existingReport.setInvestigator(investigator);
                existingReport.setReportType(type);
                existingReport.setStatus(status);
                existingReport.setDate(date);
                existingReport.setContent(content);

                dao.update(existingReport);
            }

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        reportId == -1 ? "Report created successfully." : "Report updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
