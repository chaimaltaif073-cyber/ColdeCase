package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView totalCasesText;
    private TextView activeCasesText;
    private TextView totalEvidenceText;
    private TextView totalSuspectsText;

    private RecyclerView recentCasesRecyclerView;
    private View recentCasesEmptyState;

    private CaseAdapter caseAdapter;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind layout views
        totalCasesText = findViewById(R.id.totalCases);
        activeCasesText = findViewById(R.id.activeCases);
        totalEvidenceText = findViewById(R.id.totalEvidence);
        totalSuspectsText = findViewById(R.id.totalSuspects);

        recentCasesRecyclerView = findViewById(R.id.recentCasesRecyclerView);
        recentCasesEmptyState = findViewById(R.id.recentCasesEmptyState);

        recentCasesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        caseAdapter = new CaseAdapter(new ArrayList<>(), this::openCaseDetails);
        recentCasesRecyclerView.setAdapter(caseAdapter);

        // Quick action listeners
        findViewById(R.id.cardBrowseCases)
                .setOnClickListener(v -> openCasesList());

        findViewById(R.id.cardNewCase)
                .setOnClickListener(v -> openNewCase());

        findViewById(R.id.viewAllCasesButton)
                .setOnClickListener(v -> openCasesList());

        findViewById(R.id.createFirstCaseButton)
                .setOnClickListener(v -> openNewCase());
    }

    private void openCasesList() {
        Intent intent = new Intent(MainActivity.this, CasesActivity.class);
        startActivity(intent);
    }

    private void openNewCase() {
        Intent intent = new Intent(MainActivity.this, NewCaseActivity.class);
        startActivity(intent);
    }

    private void openCaseDetails(Case item) {
        Intent intent = new Intent(MainActivity.this, CaseDetailsActivity.class);
        intent.putExtra("CASE_ID", item.getId());
        startActivity(intent);
    }

    private void loadDashboardData() {
        executor.execute(() -> {
            CaseDatabase db = CaseDatabase.getDatabase(getApplicationContext());

            int totalCases = db.caseDao().getTotalCases();
            int activeCases = db.caseDao().getActiveCases();
            int totalEvidence = db.evidenceDao().getTotalEvidenceCount();
            int totalSuspects = db.suspectDao().getTotalSuspectCount();

            List<Case> allCases = db.caseDao().getAllCases();

            // Keep up to 5 most recent cases for dashboard
            List<Case> recentCases = new ArrayList<>();
            if (allCases != null) {
                int limit = Math.min(allCases.size(), 5);
                recentCases.addAll(allCases.subList(0, limit));
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;

                totalCasesText.setText(String.format(Locale.getDefault(), "%02d", totalCases));
                activeCasesText.setText(String.format(Locale.getDefault(), "%02d", activeCases));
                totalEvidenceText.setText(String.format(Locale.getDefault(), "%02d", totalEvidence));
                totalSuspectsText.setText(String.format(Locale.getDefault(), "%02d", totalSuspects));

                caseAdapter.setCases(recentCases);

                boolean isEmpty = recentCases.isEmpty();
                recentCasesEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                recentCasesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
