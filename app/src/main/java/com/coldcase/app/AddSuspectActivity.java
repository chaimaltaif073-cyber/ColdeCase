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

import com.coldcase.app.databinding.ActivityAddSuspectBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddSuspectActivity extends BaseActivity {

    private ActivityAddSuspectBinding binding;

    private int caseId;
    private int suspectId = -1;
    private String selectedImageUri = null;

    private Suspect existingSuspect;
    private SuspectViewModel suspectViewModel;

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
                                            binding.suspectImagePreview.setImageURI(Uri.fromFile(new java.io.File(savedPath)));
                                            binding.suspectImagePreview.setVisibility(ImageView.VISIBLE);
                                        }
                                    });
                                });
                            }
                        }
                    }
            );

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            java.io.File directory = new java.io.File(getFilesDir(), "suspect_images");
            if (!directory.exists() && !directory.mkdirs()) {
                return null;
            }

            java.io.File destination = new java.io.File(directory, "suspect_" + System.currentTimeMillis() + ".jpg");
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
        binding = ActivityAddSuspectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        suspectId = getIntent().getIntExtra("SUSPECT_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        suspectViewModel = new ViewModelProvider(this).get(SuspectViewModel.class);

        String[] statuses = {
                "Primary Suspect",
                "Person of Interest",
                "Under Surveillance",
                "In Custody",
                "Cleared",
                "Unknown"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.suspectStatusSpinner.setAdapter(spinnerAdapter);

        binding.addSuspectBackButton.setOnClickListener(v -> finish());
        binding.chooseSuspectImageButton.setOnClickListener(v -> chooseImage());
        binding.saveSuspectButton.setOnClickListener(v -> saveSuspect());

        if (suspectId != -1) {
            loadSuspectForEditing();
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

    private void loadSuspectForEditing() {
        executor.execute(() -> {
            existingSuspect = CaseDatabase.getDatabase(getApplicationContext())
                    .suspectDao()
                    .getSuspectById(suspectId);

            runOnUiThread(() -> {
                if (existingSuspect == null) {
                    Toast.makeText(this, "Suspect record not found.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                binding.suspectNameInput.setText(existingSuspect.getName());
                if (existingSuspect.getAge() > 0) {
                    binding.suspectAgeInput.setText(String.valueOf(existingSuspect.getAge()));
                }
                binding.suspectDescriptionInput.setText(existingSuspect.getDescription());

                String[] statuses = {
                        "Primary Suspect",
                        "Person of Interest",
                        "Under Surveillance",
                        "In Custody",
                        "Cleared",
                        "Unknown"
                };

                for (int i = 0; i < statuses.length; i++) {
                    if (statuses[i].equalsIgnoreCase(existingSuspect.getStatus())) {
                        binding.suspectStatusSpinner.setSelection(i);
                        break;
                    }
                }

                selectedImageUri = existingSuspect.getImageUri();

                if (selectedImageUri != null && !selectedImageUri.trim().isEmpty()) {
                    try {
                        binding.suspectImagePreview.setImageURI(Uri.parse(selectedImageUri));
                        binding.suspectImagePreview.setVisibility(ImageView.VISIBLE);
                    } catch (Exception ignored) {
                    }
                }

                binding.addSuspectHeading.setText("EDIT SUSPECT");
            });
        });
    }

    private void saveSuspect() {
        String name = binding.suspectNameInput.getText().toString().trim();
        String ageStr = binding.suspectAgeInput.getText().toString().trim();
        String description = binding.suspectDescriptionInput.getText().toString().trim();
        String status = binding.suspectStatusSpinner.getSelectedItem().toString();

        if (name.isEmpty()) {
            binding.suspectNameInput.setError("Enter suspect full name.");
            binding.suspectNameInput.requestFocus();
            return;
        }

        int age = 0;
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                binding.suspectAgeInput.setError("Enter a valid age.");
                binding.suspectAgeInput.requestFocus();
                return;
            }
        }

        int finalAge = age;

        if (suspectId == -1) {
            Suspect suspect = new Suspect(
                    caseId, name, finalAge, description, status, selectedImageUri, System.currentTimeMillis()
            );

            suspectViewModel.insert(suspect, () -> {
                Toast.makeText(this, "Suspect added successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            existingSuspect.setName(name);
            existingSuspect.setAge(finalAge);
            existingSuspect.setStatus(status);
            existingSuspect.setDescription(description);
            existingSuspect.setImageUri(selectedImageUri);

            suspectViewModel.update(existingSuspect, () -> {
                Toast.makeText(this, "Suspect record updated successfully.", Toast.LENGTH_SHORT).show();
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
