package com.coldcase.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends BaseActivity {

    private ActivityMainBinding binding;
    private CaseAdapter caseAdapter;
    private CaseViewModel caseViewModel;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        binding.recentCasesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        caseAdapter = new CaseAdapter(new ArrayList<>(), this::openCaseDetails);
        binding.recentCasesRecyclerView.setAdapter(caseAdapter);

        caseViewModel.getCasesLiveData().observe(this, allCases -> {
            if (allCases == null) {
                allCases = new ArrayList<>();
            }

            List<Case> recentCases = new ArrayList<>();
            int limit = Math.min(allCases.size(), 5);
            recentCases.addAll(allCases.subList(0, limit));

            caseAdapter.setCases(recentCases);

            boolean isEmpty = recentCases.isEmpty();
            binding.recentCasesEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.recentCasesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // 3-Line Menu Button (☰)
        binding.menuButton.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));

        // Navigation Drawer Item Listener
        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_cases) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                openCasesList();
            } else if (id == R.id.nav_settings) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            } else if (id == R.id.nav_logout) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                performLogout();
            }

            return true;
        });

        // Quick action listeners
        binding.cardBrowseCases.setOnClickListener(v -> openCasesList());
        binding.cardNewCase.setOnClickListener(v -> openNewCase());
        binding.viewAllCasesButton.setOnClickListener(v -> openCasesList());
        binding.createFirstCaseButton.setOnClickListener(v -> openNewCase());

        updateAgentInfo();
    }

    private void updateAgentInfo() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String matricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "AGENT");
        String name = prefs.getString(LoginActivity.KEY_CURRENT_NAME, "Agent Principal");

        binding.currentAgentBadge.setText("Agent Badge: " + matricule);

        View headerView = binding.navigationView.getHeaderView(0);
        if (headerView != null) {
            com.coldcase.app.databinding.NavHeaderBinding headerBinding =
                    com.coldcase.app.databinding.NavHeaderBinding.bind(headerView);
            headerBinding.navHeaderAgentName.setText(name);
            headerBinding.navHeaderAgentMatricule.setText("Badge: " + matricule);
        }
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

    private void performLogout() {
        getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(LoginActivity.KEY_IS_LOGGED_IN, false)
                .apply();

        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadDashboardData() {
        caseViewModel.loadAllCases();

        executor.execute(() -> {
            CaseDatabase db = CaseDatabase.getDatabase(getApplicationContext());

            int totalCases = db.caseDao().getTotalCases();
            int activeCases = db.caseDao().getActiveCases();
            int totalEvidence = db.evidenceDao().getTotalEvidenceCount();
            int totalSuspects = db.suspectDao().getTotalSuspectCount();

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;

                binding.totalCases.setText(String.format(Locale.getDefault(), "%02d", totalCases));
                binding.activeCases.setText(String.format(Locale.getDefault(), "%02d", activeCases));
                binding.totalEvidence.setText(String.format(Locale.getDefault(), "%02d", totalEvidence));
                binding.totalSuspects.setText(String.format(Locale.getDefault(), "%02d", totalSuspects));
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAgentInfo();
        loadDashboardData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
