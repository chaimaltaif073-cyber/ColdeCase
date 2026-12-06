package com.coldcase.app;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditCaseActivity extends AppCompatActivity {

    private EditText titleInput;
    private EditText categoryInput;
    private EditText statusInput;
    private EditText priorityInput;
    private EditText locationInput;
    private EditText descriptionInput;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private int caseId;
    private Case currentCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_case);

        titleInput = findViewById(R.id.editTitle);
        categoryInput = findViewById(R.id.editCategory);
        statusInput = findViewById(R.id.editStatus);
        priorityInput = findViewById(R.id.editPriority);
        locationInput = findViewById(R.id.editLocation);
        descriptionInput = findViewById(R.id.editDescription);

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        findViewById(R.id.editBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.cancelEditButton).setOnClickListener(v -> finish());
        findViewById(R.id.updateCaseButton).setOnClickListener(v -> updateCase());

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadCase();
    }

    private void loadCase() {
        executor.execute(() -> {
            currentCase = CaseDatabase.getDatabase(getApplicationContext())
                    .caseDao()
                    .getCaseById(caseId);

            runOnUiThread(() -> {
                if (currentCase == null) {
                    Toast.makeText(this, "Case not found.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                titleInput.setText(currentCase.getTitle());
                categoryInput.setText(currentCase.getCategory());
                statusInput.setText(currentCase.getStatus());
                priorityInput.setText(currentCase.getPriority());
                locationInput.setText(currentCase.getLocation());
                descriptionInput.setText(currentCase.getDescription());
            });
        });
    }

    private void updateCase() {
        if (currentCase == null) return;

        String title = titleInput.getText().toString().trim();
        String category = categoryInput.getText().toString().trim();
        String status = statusInput.getText().toString().trim();
        String priority = priorityInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        if (title.isEmpty() || category.isEmpty()
                || status.isEmpty() || priority.isEmpty()
                || location.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please complete all required fields.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        currentCase.setTitle(title);
        currentCase.setCategory(category);
        currentCase.setStatus(status);
        currentCase.setPriority(priority);
        currentCase.setLocation(location);
        currentCase.setDescription(description);

        executor.execute(() -> {
            CaseDatabase.getDatabase(getApplicationContext())
                    .caseDao()
                    .update(currentCase);

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        "Case updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                setResult(RESULT_OK);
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
