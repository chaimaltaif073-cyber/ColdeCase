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

public class AddSuspectActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText ageInput;
    private EditText descriptionInput;
    private Spinner statusSpinner;
    private ImageView imagePreview;
    private TextView imageButton;

    private int caseId;
    private int suspectId = -1;
    private String selectedImageUri = null;

    private Suspect existingSuspect;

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
        setContentView(R.layout.activity_add_suspect);

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        suspectId = getIntent().getIntExtra("SUSPECT_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        nameInput = findViewById(R.id.suspectNameInput);
        ageInput = findViewById(R.id.suspectAgeInput);
        descriptionInput = findViewById(R.id.suspectDescriptionInput);
        statusSpinner = findViewById(R.id.suspectStatusSpinner);
        imagePreview = findViewById(R.id.suspectImagePreview);
        imageButton = findViewById(R.id.chooseSuspectImageButton);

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

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        statusSpinner.setAdapter(spinnerAdapter);

        findViewById(R.id.addSuspectBackButton)
                .setOnClickListener(v -> finish());

        imageButton.setOnClickListener(v -> chooseImage());

        findViewById(R.id.saveSuspectButton)
                .setOnClickListener(v -> saveSuspect());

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
            existingSuspect = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .suspectDao()
                    .getSuspectById(suspectId);

            runOnUiThread(() -> {

                if (existingSuspect == null) {
                    Toast.makeText(
                            this,
                            "Suspect record not found.",
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();
                    return;
                }

                nameInput.setText(existingSuspect.getName());
                if (existingSuspect.getAge() > 0) {
                    ageInput.setText(String.valueOf(existingSuspect.getAge()));
                }
                descriptionInput.setText(existingSuspect.getDescription());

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
                        statusSpinner.setSelection(i);
                        break;
                    }
                }

                selectedImageUri = existingSuspect.getImageUri();

                if (selectedImageUri != null
                        && !selectedImageUri.trim().isEmpty()) {
                    try {
                        imagePreview.setImageURI(Uri.parse(selectedImageUri));
                        imagePreview.setVisibility(ImageView.VISIBLE);
                    } catch (Exception ignored) {
                    }
                }

                TextView heading = findViewById(R.id.addSuspectHeading);
                heading.setText("EDIT SUSPECT");
            });
        });
    }

    private void saveSuspect() {

        String name = nameInput.getText().toString().trim();
        String ageStr = ageInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String status = statusSpinner.getSelectedItem().toString();

        if (name.isEmpty()) {
            nameInput.setError("Enter suspect full name.");
            nameInput.requestFocus();
            return;
        }

        int age = 0;
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                ageInput.setError("Enter a valid age.");
                ageInput.requestFocus();
                return;
            }
        }

        int finalAge = age;

        executor.execute(() -> {

            SuspectDao dao = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .suspectDao();

            if (suspectId == -1) {

                Suspect suspect = new Suspect(
                        caseId,
                        name,
                        finalAge,
                        description,
                        status,
                        selectedImageUri,
                        System.currentTimeMillis()
                );

                dao.insert(suspect);

            } else {

                existingSuspect.setName(name);
                existingSuspect.setAge(finalAge);
                existingSuspect.setStatus(status);
                existingSuspect.setDescription(description);
                existingSuspect.setImageUri(selectedImageUri);

                dao.update(existingSuspect);
            }

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        suspectId == -1
                                ? "Suspect added successfully."
                                : "Suspect record updated successfully.",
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
