package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivityCasesBinding;

import java.util.ArrayList;

public class CasesActivity extends BaseActivity {

    private ActivityCasesBinding binding;
    private CaseAdapter adapter;
    private CaseViewModel caseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityCasesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ViewModel
        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // RecyclerView
        binding.casesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CaseAdapter(this::openCaseDetails);
        binding.casesRecyclerView.setAdapter(adapter);

        // Observe LiveData
        caseViewModel.getCasesLiveData().observe(this, cases -> {
            if (cases == null) {
                cases = new ArrayList<>();
            }

            adapter.submitList(new ArrayList<>(cases));

            boolean isEmpty = cases.isEmpty();
            binding.emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.casesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Back button
        binding.backButton.setOnClickListener(v -> finish());

        // New case button
        binding.newCaseButton.setOnClickListener(v -> {
            Intent intent = new Intent(CasesActivity.this, NewCaseActivity.class);
            startActivity(intent);
        });
    }

    private void openCaseDetails(Case item) {
        Intent intent = new Intent(CasesActivity.this, CaseDetailsActivity.class);
        intent.putExtra("CASE_ID", item.getId());
        startActivity(intent);
    }

    private void loadCases() {
        caseViewModel.loadAllCases();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCases();
    }
}
