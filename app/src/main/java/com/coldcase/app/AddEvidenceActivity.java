package com.coldcase.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityAddEvidenceBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEvidenceActivity extends BaseActivity {

    private ActivityAddEvidenceBinding binding;

    private int caseId;
    private int evidenceId = -1;
    private String selectedImageUri = null;

    private Evidence existingEvidence;
    private EvidenceViewModel evidenceViewModel;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri uri = result.getData().getData();
                            if (uri != null) {
                                executor.execute(() -> {
                                    String savedPath = saveImageToInternalStorage(uri);
                                    runOnUiThread(() -> {
                                        if (savedPath != null) {
                                            selectedImageUri = savedPath;
                                            binding.evidenceImagePreview.setImageURI(Uri.fromFile(new java.io.File(savedPath)));
                                            binding.evidenceImagePreview.setVisibility(ImageView.VISIBLE);
                                        }
                                    });
                                });
                            }
                        }
                    }
            );

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            java.io.File directory = new java.io.File(getFilesDir(), "evidence_images");
            if (!directory.exists() && !directory.mkdirs()) {
                return null;
            }

            java.io.File destination = new java.io.File(directory, "evidence_" + System.currentTimeMillis() + ".jpg");
            try (java.io.InputStream input = getContentResolver().openInputStream(imageUri);
                 java.io.OutputStream output = new java.io.FileOutputStream(destination)) {
                if (input == null) return null;
                byte[] buffer = new byte[8192];
                int length;
                while ((length = input.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }
            }
            return destination.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEvidenceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        evidenceId = getIntent().getIntExtra("EVIDENCE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        evidenceViewModel = new ViewModelProvider(this).get(EvidenceViewModel.class);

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
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.evidenceCategorySpinner.setAdapter(spinnerAdapter);

        binding.addEvidenceBackButton.setOnClickListener(v -> finish());
        binding.chooseEvidenceImageButton.setOnClickListener(v -> chooseImage());
        binding.saveEvidenceButton.setOnClickListener(v -> saveEvidence());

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
            existingEvidence = CaseDatabase.getDatabase(getApplicationContext())
                    .evidenceDao()
                    .getEvidenceById(evidenceId);

            runOnUiThread(() -> {
                if (existingEvidence == null) {
                    Toast.makeText(this, "Evidence not found.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                binding.evidenceTitleInput.setText(existingEvidence.getTitle());
                binding.evidenceDescriptionInput.setText(existingEvidence.getDescription());
                binding.evidenceLocationInput.setText(existingEvidence.getLocationFound());

                String[] categories = {
                        "Document",
                        "Photograph",
                        "Digital record",
                        "Object",
                        "Other"
                };

                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(existingEvidence.getCategory())) {
                        binding.evidenceCategorySpinner.setSelection(i);
                        break;
                    }
                }

                selectedImageUri = existingEvidence.getImageUri();

                if (selectedImageUri != null && !selectedImageUri.trim().isEmpty()) {
                    try {
                        binding.evidenceImagePreview.setImageURI(Uri.parse(selectedImageUri));
                        binding.evidenceImagePreview.setVisibility(ImageView.VISIBLE);
                    } catch (Exception ignored) {
                    }
                }

                binding.addEvidenceHeading.setText("EDIT EVIDENCE");
            });
        });
    }

    private void saveEvidence() {
        String title = binding.evidenceTitleInput.getText().toString().trim();
        String description = binding.evidenceDescriptionInput.getText().toString().trim();
        String location = binding.evidenceLocationInput.getText().toString().trim();
        String category = binding.evidenceCategorySpinner.getSelectedItem().toString();

        if (title.isEmpty()) {
            binding.evidenceTitleInput.setError("Enter an evidence title.");
            binding.evidenceTitleInput.requestFocus();
            return;
        }

        if (evidenceId == -1) {
            Evidence evidence = new Evidence(
                    caseId, title, category, description, location, selectedImageUri, System.currentTimeMillis()
            );

            evidenceViewModel.insert(evidence, () -> {
                Toast.makeText(this, "Evidence added successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            existingEvidence.setTitle(title);
            existingEvidence.setCategory(category);
            existingEvidence.setDescription(description);
            existingEvidence.setLocationFound(location);
            existingEvidence.setImageUri(selectedImageUri);

            evidenceViewModel.update(existingEvidence, () -> {
                Toast.makeText(this, "Evidence updated successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
