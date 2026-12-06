package com.coldcase.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.net.Uri;
import android.widget.ImageView;
import android.view.ViewGroup;
import android.graphics.Color;
import android.util.TypedValue;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class InvestigationBoardActivity extends AppCompatActivity {

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private int caseId;

    private RecyclerView recyclerView;
    private TextView emptyState;
    private TextView boardTitle;
    private TextView boardNumber;

    private BoardTaskAdapter adapter;
    private BoardPhotoAdapter photoAdapter;

    private ActivityResultLauncher<String> photoPicker;
    private ActivityResultLauncher<String> boardPhotoPicker;

    private ImageView taskPhotoPreview;
    private ImageView dialogPhotoPreview;

    private String selectedTaskPhotoPath = null;
    private String selectedBoardPhotoPath = null;

    private RecyclerView photosRecyclerView;
    private TextView emptyBoardPhotos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        photoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        executor.execute(() -> {
                            String savedPath = saveImageToInternalStorage(uri);

                            runOnUiThread(() -> {
                                if (savedPath != null) {
                                    selectedTaskPhotoPath = savedPath;

                                    if (taskPhotoPreview != null) {
                                        taskPhotoPreview.setImageURI(
                                                Uri.fromFile(new File(savedPath))
                                        );
                                        taskPhotoPreview.setVisibility(View.VISIBLE);
                                    }
                                }
                            });
                        });
                    }
                }
        );

        boardPhotoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        executor.execute(() -> {
                            String savedPath = saveImageToInternalStorage(uri);

                            runOnUiThread(() -> {
                                if (savedPath != null) {
                                    selectedBoardPhotoPath = savedPath;

                                    if (dialogPhotoPreview != null) {
                                        dialogPhotoPreview.setImageURI(
                                                Uri.fromFile(new File(savedPath))
                                        );
                                        dialogPhotoPreview.setVisibility(View.VISIBLE);
                                    }
                                }
                            });
                        });
                    }
                }
        );

        setContentView(R.layout.activity_investigation_board);

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recyclerView = findViewById(R.id.boardTasksRecyclerView);
        emptyState = findViewById(R.id.emptyBoardState);
        boardTitle = findViewById(R.id.boardCaseTitle);
        boardNumber = findViewById(R.id.boardCaseNumber);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );
        adapter = new BoardTaskAdapter(
                new BoardTaskAdapter.TaskActions() {

                    @Override
                    public void onChangeStatus(BoardTask task) {
                        changeTaskStatus(task);
                    }

                    @Override
                    public void onDelete(BoardTask task) {
                        confirmDelete(task);
                    }
                }
        );

        recyclerView.setAdapter(adapter);

        photosRecyclerView = findViewById(R.id.boardPhotosRecyclerView);
        emptyBoardPhotos = findViewById(R.id.emptyBoardPhotos);
        photosRecyclerView.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        photoAdapter = new BoardPhotoAdapter(new BoardPhotoAdapter.PhotoActions() {
            @Override
            public void onDelete(BoardPhoto photo) {
                confirmDeletePhoto(photo);
            }
        });
        photosRecyclerView.setAdapter(photoAdapter);

        findViewById(R.id.boardBackButton)
                .setOnClickListener(v -> finish());

        findViewById(R.id.addBoardTaskButton)
                .setOnClickListener(v -> showAddTaskDialog());

        findViewById(R.id.addBoardPhotoButton)
                .setOnClickListener(v -> showAddPhotoDialog());

        findViewById(R.id.viewFinalBoardButton)
                .setOnClickListener(v -> {
                    Intent intent = new Intent(InvestigationBoardActivity.this, FinalCrimeBoardActivity.class);
                    intent.putExtra("CASE_ID", caseId);
                    startActivity(intent);
                });

        loadCaseHeader();
        loadTasks();
        loadPhotos();
    }

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            File directory = new File(getFilesDir(), "board_photos");

            if (!directory.exists() && !directory.mkdirs()) {
                return null;
            }

            File destination = new File(
                    directory,
                    "photo_" + System.currentTimeMillis() + ".jpg"
            );

            InputStream inputStream =
                    getContentResolver().openInputStream(imageUri);

            if (inputStream == null) {
                return null;
            }

            try (InputStream input = inputStream;
                 OutputStream output = new FileOutputStream(destination)) {

                byte[] buffer = new byte[8192];
                int length;

                while ((length = input.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }
            }

            return destination.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void loadCaseHeader() {
        executor.execute(() -> {
            Case item = CaseDatabase.getDatabase(getApplicationContext())
                    .caseDao()
                    .getCaseById(caseId);

            runOnUiThread(() -> {
                if (item == null) {
                    Toast.makeText(this, "Case not found.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                boardTitle.setText(item.getTitle());
                boardNumber.setText(item.getCaseNumber());
            });
        });
    }

    private void loadTasks() {
        executor.execute(() -> {
            List<BoardTask> tasks =
                    CaseDatabase.getDatabase(getApplicationContext())
                            .boardTaskDao()
                            .getTasksForCase(caseId);

            runOnUiThread(() -> {
                adapter.setTasks(tasks);

                boolean isEmpty = tasks.isEmpty();

                emptyState.setVisibility(
                        isEmpty ? View.VISIBLE : View.GONE
                );

                recyclerView.setVisibility(
                        isEmpty ? View.GONE : View.VISIBLE
                );
            });
        });
    }

    private void loadPhotos() {
        executor.execute(() -> {
            List<BoardPhoto> photos =
                    CaseDatabase.getDatabase(getApplicationContext())
                            .boardPhotoDao()
                            .getPhotosForCase(caseId);

            runOnUiThread(() -> {
                photoAdapter.setPhotos(photos);

                boolean isEmpty = photos.isEmpty();

                emptyBoardPhotos.setVisibility(
                        isEmpty ? View.VISIBLE : View.GONE
                );

                photosRecyclerView.setVisibility(
                        isEmpty ? View.GONE : View.VISIBLE
                );
            });
        });
    }

    private void showAddTaskDialog() {

        selectedTaskPhotoPath = null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Task title");
        layout.addView(titleInput);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Task description");
        descriptionInput.setMinLines(3);
        descriptionInput.setGravity(
                android.view.Gravity.TOP
        );
        layout.addView(descriptionInput);

        Button choosePhotoButton = new Button(this);
        choosePhotoButton.setText("CHOOSE PHOTO");
        layout.addView(choosePhotoButton);

        taskPhotoPreview = new ImageView(this);
        taskPhotoPreview.setVisibility(View.GONE);
        taskPhotoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        220
                );

        imageParams.topMargin = 12;
        layout.addView(taskPhotoPreview, imageParams);

        choosePhotoButton.setOnClickListener(v ->
                photoPicker.launch("image/*")
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Board Task")
                .setView(layout)
                .setPositiveButton("ADD TASK", null)
                .setNegativeButton("CANCEL", (d, which) -> {
                    taskPhotoPreview = null;
                })
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String title = titleInput.getText()
                                .toString().trim();

                        String description = descriptionInput.getText()
                                .toString().trim();

                        if (title.isEmpty()) {
                            titleInput.setError("Title is required");
                            return;
                        }

                        BoardTask task = new BoardTask(
                                caseId,
                                title,
                                description,
                                "Pending",
                                "Medium",
                                selectedTaskPhotoPath,
                                System.currentTimeMillis()
                        );

                        executor.execute(() -> {
                            CaseDatabase.getDatabase(getApplicationContext())
                                    .boardTaskDao()
                                    .insert(task);

                            runOnUiThread(() -> {
                                taskPhotoPreview = null;
                                loadTasks();
                            });
                        });

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    private void showAddPhotoDialog() {
        selectedBoardPhotoPath = null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText captionInput = new EditText(this);
        captionInput.setHint("Photo caption / note");
        layout.addView(captionInput);

        Button choosePhotoButton = new Button(this);
        choosePhotoButton.setText("CHOOSE PHOTO");
        layout.addView(choosePhotoButton);

        dialogPhotoPreview = new ImageView(this);
        dialogPhotoPreview.setVisibility(View.GONE);
        dialogPhotoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        220
                );

        imageParams.topMargin = 12;
        layout.addView(dialogPhotoPreview, imageParams);

        choosePhotoButton.setOnClickListener(v ->
                boardPhotoPicker.launch("image/*")
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Pin Photo to Board")
                .setView(layout)
                .setPositiveButton("PIN PHOTO", null)
                .setNegativeButton("CANCEL", (d, which) -> {
                    dialogPhotoPreview = null;
                })
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        if (selectedBoardPhotoPath == null || selectedBoardPhotoPath.isEmpty()) {
                            Toast.makeText(this, "Please choose a photo first", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String caption = captionInput.getText().toString().trim();

                        BoardPhoto photo = new BoardPhoto(
                                caseId,
                                selectedBoardPhotoPath,
                                caption,
                                0f,
                                0f,
                                System.currentTimeMillis()
                        );

                        executor.execute(() -> {
                            CaseDatabase.getDatabase(getApplicationContext())
                                    .boardPhotoDao()
                                    .insert(photo);

                            runOnUiThread(() -> {
                                dialogPhotoPreview = null;
                                loadPhotos();
                            });
                        });

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    private void changeTaskStatus(BoardTask task) {

        String nextStatus;

        if ("Pending".equals(task.getStatus())) {
            nextStatus = "In Progress";
        } else if ("In Progress".equals(task.getStatus())) {
            nextStatus = "Completed";
        } else {
            nextStatus = "Pending";
        }

        task.setStatus(nextStatus);

        executor.execute(() -> {
            CaseDatabase.getDatabase(getApplicationContext())
                    .boardTaskDao()
                    .update(task);

            runOnUiThread(() -> loadTasks());
        });
    }

    private void confirmDelete(BoardTask task) {

        new AlertDialog.Builder(this)
                .setTitle("Delete task")
                .setMessage("Delete this task from the board?")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> {

                    executor.execute(() -> {
                        CaseDatabase.getDatabase(getApplicationContext())
                                .boardTaskDao()
                                .delete(task);

                        runOnUiThread(() -> {
                            loadTasks();

                            Toast.makeText(
                                    this,
                                    "Task deleted.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        });
                    });
                })
                .show();
    }

    private void confirmDeletePhoto(BoardPhoto photo) {
        new AlertDialog.Builder(this)
                .setTitle("Remove photo")
                .setMessage("Remove this pinned photo from the investigation board?")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("REMOVE", (dialog, which) -> {
                    executor.execute(() -> {
                        CaseDatabase.getDatabase(getApplicationContext())
                                .boardPhotoDao()
                                .delete(photo);

                        runOnUiThread(() -> {
                            loadPhotos();
                            Toast.makeText(this, "Photo removed.", Toast.LENGTH_SHORT).show();
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
