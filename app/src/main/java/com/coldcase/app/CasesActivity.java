package com.coldcase.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CasesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView emptyState;
    private CaseAdapter adapter;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cases);

        recyclerView = findViewById(R.id.casesRecyclerView);
        emptyState = findViewById(R.id.emptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CaseAdapter(
                new ArrayList<>(),
                item -> {
                    Intent intent = new Intent(
                            CasesActivity.this,
                            CaseDetailsActivity.class
                    );

                    intent.putExtra("CASE_ID", item.getId());
                    startActivity(intent);
                }
        );
        recyclerView.setAdapter(adapter);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.newCaseButton).setOnClickListener(v -> {
            Intent intent = new Intent(
                    CasesActivity.this,
                    NewCaseActivity.class
            );
            startActivity(intent);
        });
        loadCases();
    }

    private void loadCases() {
        executor.execute(() -> {
            List<Case> cases =
                    CaseDatabase.getDatabase(getApplicationContext())
                            .caseDao()
                            .getAllCases();

            runOnUiThread(() -> {
                adapter.setCases(cases);

                if (cases.isEmpty()) {
                    emptyState.setVisibility(TextView.VISIBLE);
                    recyclerView.setVisibility(RecyclerView.GONE);
                } else {
                    emptyState.setVisibility(TextView.GONE);
                    recyclerView.setVisibility(RecyclerView.VISIBLE);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadCases();
    }
}
