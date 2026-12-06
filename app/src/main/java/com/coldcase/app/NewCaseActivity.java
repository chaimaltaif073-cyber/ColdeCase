package com.coldcase.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NewCaseActivity extends AppCompatActivity {

    private EditText titleInput;
    private EditText categoryInput;
    private EditText priorityInput;
    private EditText locationInput;
    private EditText descriptionInput;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_case);

        titleInput = findViewById(R.id.inputTitle);
        categoryInput = findViewById(R.id.inputCategory);
        priorityInput = findViewById(R.id.inputPriority);
        locationInput = findViewById(R.id.inputLocation);
        descriptionInput = findViewById(R.id.inputDescription);

        Button saveButton = findViewById(R.id.saveCaseButton);
        Button cancelButton = findViewById(R.id.cancelCaseButton);

        cancelButton.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> saveCase());
        findViewById(R.id.formBackButton).setOnClickListener(v -> finish());
    }

    private void saveCase() {

        String title = titleInput.getText().toString().trim();
        String category = categoryInput.getText().toString().trim();
        String priority = priorityInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        if (title.isEmpty() || category.isEmpty()
                || priority.isEmpty() || location.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please complete all required fields.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String caseNumber = "CC-" +
                System.currentTimeMillis();

        Case newCase = new Case(
                caseNumber,
                title,
                category,
                "Active",
                priority,
                location,
                description,
                System.currentTimeMillis()
        );

        executor.execute(() -> {

            CaseDatabase.getDatabase(getApplicationContext())
                    .caseDao()
                    .insert(newCase);

            runOnUiThread(() -> {
                Toast.makeText(
                        NewCaseActivity.this,
                        "Case saved successfully.",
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
