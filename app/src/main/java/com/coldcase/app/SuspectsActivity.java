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

public class SuspectsActivity extends AppCompatActivity {

    private int caseId;

    private TextView caseTitle;
    private TextView emptyState;
    private RecyclerView recyclerView;

    private SuspectAdapter adapter;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suspects);

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        caseTitle = findViewById(R.id.suspectsCaseTitle);
        emptyState = findViewById(R.id.suspectsEmptyState);
        recyclerView = findViewById(R.id.suspectsRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SuspectAdapter(
                new ArrayList<>(),
                this::showSuspectOptions
        );

        recyclerView.setAdapter(adapter);

        findViewById(R.id.suspectsBackButton)
                .setOnClickListener(v -> finish());

        findViewById(R.id.addSuspectButton)
                .setOnClickListener(v -> openAddSuspect());

        loadCaseTitle();
        loadSuspects();
    }

    private void loadCaseTitle() {
        executor.execute(() -> {
            Case item = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .caseDao()
                    .getCaseById(caseId);

            runOnUiThread(() -> {
                if (item != null) {
                    caseTitle.setText(item.getTitle());
                }
            });
        });
    }

    private void loadSuspects() {
        executor.execute(() -> {
            List<Suspect> list = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .suspectDao()
                    .getSuspectsForCase(caseId);

            runOnUiThread(() -> {
                adapter.setSuspectList(list);

                boolean isEmpty = list == null || list.isEmpty();

                emptyState.setVisibility(
                        isEmpty ? TextView.VISIBLE : TextView.GONE
                );

                recyclerView.setVisibility(
                        isEmpty ? RecyclerView.GONE : RecyclerView.VISIBLE
                );
            });
        });
    }

    private void openAddSuspect() {
        Intent intent = new Intent(this, AddSuspectActivity.class);
        intent.putExtra("CASE_ID", caseId);
        startActivity(intent);
    }

    private void showSuspectOptions(Suspect suspect) {

        String[] options = {
                "View / Edit",
                "Delete"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(suspect.getName())
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        Intent intent = new Intent(
                                this,
                                AddSuspectActivity.class
                        );

                        intent.putExtra("CASE_ID", caseId);
                        intent.putExtra("SUSPECT_ID", suspect.getId());

                        startActivity(intent);

                    } else if (which == 1) {
                        confirmDelete(suspect);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(Suspect suspect) {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete suspect")
                .setMessage("Do you really want to delete this suspect record?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {
                        CaseDatabase.getDatabase(getApplicationContext())
                                .suspectDao()
                                .delete(suspect);

                        runOnUiThread(() -> {
                            Toast.makeText(
                                    this,
                                    "Suspect deleted.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadSuspects();
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (caseId != -1) {
            loadSuspects();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
