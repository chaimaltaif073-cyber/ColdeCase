package com.coldcase.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEvidenceActivity extends AppCompatActivity {

    private EditText titleInput;
    private EditText descriptionInput;
    private EditText locationInput;
    private Spinner categorySpinner;
    private ImageView imagePreview;
    private TextView imageButton;

    private int caseId;
    private int evidenceId = -1;
    private String selectedImageUri = null;

    private Evidence existingEvidence;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            Uri uri = result.getData().getData();

                            if (uri != null) {
                                selectedImageUri = uri.toString();

                                try {
                                    getContentResolver().takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                                } catch (Exception ignored) {
                                }

                                imagePreview.setImageURI(uri);
                                imagePreview.setVisibility(ImageView.VISIBLE);
                            }
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_evidence);

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        evidenceId = getIntent().getIntExtra("EVIDENCE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleInput = findViewById(R.id .evidenceTitleInput);
        descriptionInput = findViewById(R.id.evidenceDescriptionInput);
        locationInput = findViewById(R.id.evidenceLocationInput);
        categorySpinner = findViewById(R.id.evidenceCategorySpinner);
        imagePreview = findViewById(R.id.evidenceImagePreview);
        imageButton = findViewById(R.id.chooseEvidenceImageButton);

        String[] categories = {
                "Document",
                "Photograph",
                "Digital record",
                "Object",
                "Other"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(spinnerAdapter);

        findViewById(R.id.addEvidenceBackButton)
                .setOnClickListener(v -> finish());

        imageButton.setOnClickListener(v -> chooseImage());

        findViewById(R.id.saveEvidenceButton)
                .setOnClickListener(v -> saveEvidence());

        if (evidenceId != -1) {
            loadEvidenceForEditing();
        }
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        imagePicker.launch(intent);
    }

    private void loadEvidenceForEditing() {

        executor.execute(() -> {
            existingEvidence = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .evidenceDao()
                    .getEvidenceById(evidenceId);

            runOnUiThread(() -> {

                if (existingEvidence == null) {
                    Toast.makeText(
                            this,
                            "Evidence not found.",
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();
                    return;
                }

                titleInput.setText(existingEvidence.getTitle());
                descriptionInput.setText(existingEvidence.getDescription());
                locationInput.setText(existingEvidence.getLocationFound());

                String[] categories = {
                        "Document",
                        "Photograph",
                        "Digital record",
                        "Object",
                        "Other"
                };

                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(existingEvidence.getCategory())) {
                        categorySpinner.setSelection(i);
                        break;
                    }
                }

                selectedImageUri = existingEvidence.getImageUri();

                if (selectedImageUri != null
                        && !selectedImageUri.trim().isEmpty()) {
                    try {
                        imagePreview.setImageURI(Uri.parse(selectedImageUri));
                        imagePreview.setVisibility(ImageView.VISIBLE);
                    } catch (Exception ignored) {
                    }
                }

                TextView heading = findViewById(R.id.addEvidenceHeading);
                heading.setText("EDIT EVIDENCE");
            });
        });
    }

    private void saveEvidence() {

        String title = titleInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();

        if (title.isEmpty()) {
            titleInput.setError("Enter an evidence title.");
            titleInput.requestFocus();
            return;
        }

        executor.execute(() -> {

            EvidenceDao dao = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .evidenceDao();

            if (evidenceId == -1) {

                Evidence evidence = new Evidence(
                        caseId,
                        title,
                        category,
                        description,
                        location,
                        selectedImageUri,
                        System.currentTimeMillis()
                );

                dao.insert(evidence);

            } else {

                existingEvidence.setTitle(title);
                existingEvidence.setCategory(category);
                existingEvidence.setDescription(description);
                existingEvidence.setLocationFound(location);
                existingEvidence.setImageUri(selectedImageUri);

                dao.update(existingEvidence);
            }

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        evidenceId == -1
                                ? "Evidence added successfully."
                                : "Evidence updated successfully.",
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
