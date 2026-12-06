
package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CaseDetailsActivity extends AppCompatActivity {

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private TextView caseNumber;
    private TextView caseTitle;
    private TextView caseCategory;
    private TextView caseStatus;
    private TextView casePriority;
    private TextView caseLocation;
    private TextView caseDescription;
    private TextView caseCreatedAt;

    private int caseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_case_details);

        // Get the selected case ID
        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(
                    this,
                    "Invalid case identifier.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Connect layout components
        caseNumber = findViewById(R.id.detailCaseNumber);
        caseTitle = findViewById(R.id.detailCaseTitle);
        caseCategory = findViewById(R.id.detailCategory);
        caseStatus = findViewById(R.id.detailStatus);
        casePriority = findViewById(R.id.detailPriority);
        caseLocation = findViewById(R.id.detailLocation);
        caseDescription = findViewById(R.id.detailDescription);
        caseCreatedAt = findViewById(R.id.detailCreatedAt);

        // Back button
        findViewById(R.id.detailsBackButton)
                .setOnClickListener(v -> finish());

        // Edit case button
        findViewById(R.id.editCaseButton)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            CaseDetailsActivity.this,
                            EditCaseActivity.class
                    );

                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });

        // Open investigation board
        findViewById(R.id.openInvestigationBoardButton)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            CaseDetailsActivity.this,
                            InvestigationBoardActivity.class
                    );

                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });

        // Open evidence management
        findViewById(R.id.openEvidenceButton)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            CaseDetailsActivity.this,
                            EvidenceActivity.class
                    );

                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });

        // Open suspects management
        findViewById(R.id.openSuspectsButton)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            CaseDetailsActivity.this,
                            SuspectsActivity.class
                    );

                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });

        // Open witnesses management
        findViewById(R.id.openWitnessesButton)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            CaseDetailsActivity.this,
                            WitnessesActivity.class
                    );

                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });

        // Open reports management
        findViewById(R.id.openReportsButton)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            CaseDetailsActivity.this,
                            ReportsActivity.class
                    );

                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });
    }

    // Load case information from Room database
    private void loadCaseDetails() {

        executor.execute(() -> {

            Case item = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .caseDao()
                    .getCaseById(caseId);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (item == null) {

                    Toast.makeText(
                            this,
                            "Case not found.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                    return;
                }

                // Display basic information
                caseNumber.setText(item.getCaseNumber());
                caseTitle.setText(item.getTitle());
                caseCategory.setText(item.getCategory());
                caseStatus.setText(item.getStatus());
                casePriority.setText(item.getPriority());
                caseLocation.setText(item.getLocation());

                // Display description
                String description = item.getDescription();

                if (description == null || description.trim().isEmpty()) {
                    description = "No description provided.";
                }

                caseDescription.setText(description);

                // Format creation date
                String date = new SimpleDateFormat(
                        "dd MMMM yyyy, HH:mm",
                        Locale.getDefault()
                ).format(new Date(item.getCreatedAt()));

                caseCreatedAt.setText(date);
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1 && !executor.isShutdown()) {
            loadCaseDetails();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
