package com.coldcase.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coldcase.app.databinding.ActivityInvestigationBoardBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InvestigationBoardActivity extends BaseActivity {

    private ActivityInvestigationBoardBinding binding;

    private int caseId;

    private BoardTaskAdapter adapter;
    private BoardPhotoAdapter photoAdapter;

    private BoardTaskViewModel boardTaskViewModel;
    private BoardPhotoViewModel boardPhotoViewModel;
    private CaseViewModel caseViewModel;

    private ActivityResultLauncher<String> photoPicker;
    private ActivityResultLauncher<String> boardPhotoPicker;

    private ImageView taskPhotoPreview;
    private ImageView dialogPhotoPreview;

    private String selectedTaskPhotoPath = null;
    private String selectedBoardPhotoPath = null;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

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
                                        taskPhotoPreview.setImageURI(Uri.fromFile(new File(savedPath)));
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
                                        dialogPhotoPreview.setImageURI(Uri.fromFile(new File(savedPath)));
                                        dialogPhotoPreview.setVisibility(View.VISIBLE);
                                    }
                                }
                            });
                        });
                    }
                }
        );

        binding = ActivityInvestigationBoardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ViewModels
        boardTaskViewModel = new ViewModelProvider(this).get(BoardTaskViewModel.class);
        boardPhotoViewModel = new ViewModelProvider(this).get(BoardPhotoViewModel.class);
        caseViewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // RecyclerViews
        binding.boardTasksRecyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        adapter = new BoardTaskAdapter(new BoardTaskAdapter.TaskActions() {
            @Override
            public void onChangeStatus(BoardTask task) {
                changeTaskStatus(task);
            }

            @Override
            public void onDelete(BoardTask task) {
                confirmDelete(task);
            }
        });
        binding.boardTasksRecyclerView.setAdapter(adapter);

        binding.boardPhotosRecyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        photoAdapter = new BoardPhotoAdapter(photo -> confirmDeletePhoto(photo));
        binding.boardPhotosRecyclerView.setAdapter(photoAdapter);

        // LiveData Observation
        boardTaskViewModel.getTasksListLiveData().observe(this, tasks -> {
            if (tasks == null) return;
            adapter.setTasks(tasks);

            int totalTasks = tasks.size();
            int completedTasks = 0;
            for (BoardTask t : tasks) {
                if ("Completed".equalsIgnoreCase(t.getStatus()) || "Done".equalsIgnoreCase(t.getStatus())) {
                    completedTasks++;
                }
            }
            int progressPercent = totalTasks > 0 ? (completedTasks * 100) / totalTasks : 0;

            String caseNum = binding.boardCaseNumber.getText().toString();
            if (caseNum.contains("•")) {
                caseNum = caseNum.split("•")[0].trim();
            }
            binding.boardCaseNumber.setText(caseNum + " • Progress: " + progressPercent + "% (" + completedTasks + "/" + totalTasks + " tasks)");

            boolean isEmpty = tasks.isEmpty();
            binding.emptyBoardState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.boardTasksRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        boardPhotoViewModel.getPhotosListLiveData().observe(this, photos -> {
            if (photos == null) return;
            photoAdapter.setPhotos(photos);

            boolean isEmpty = photos.isEmpty();
            binding.emptyBoardPhotos.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.boardPhotosRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        caseViewModel.getSingleCaseLiveData().observe(this, item -> {
            if (item == null) {
                Toast.makeText(this, "Case not found.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            binding.boardCaseTitle.setText(item.getTitle());
            binding.boardCaseNumber.setText(item.getCaseNumber());
        });

        // Navigation
        binding.boardBackButton.setOnClickListener(v -> finish());
        binding.addBoardTaskButton.setOnClickListener(v -> showAddTaskDialog());
        binding.addBoardPhotoButton.setOnClickListener(v -> showAddPhotoDialog());
        binding.viewFinalBoardButton.setOnClickListener(v -> {
            Intent intent = new Intent(InvestigationBoardActivity.this, FinalCrimeBoardActivity.class);
            intent.putExtra("CASE_ID", caseId);
            startActivity(intent);
        });

        loadData();
    }

    private void loadData() {
        caseViewModel.loadCaseById(caseId);
        boardTaskViewModel.loadTasksForCase(caseId);
        boardPhotoViewModel.loadPhotosForCase(caseId);
    }

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            File directory = new File(getFilesDir(), "board_photos");
            if (!directory.exists() && !directory.mkdirs()) {
                return null;
            }

            File destination = new File(directory, "photo_" + System.currentTimeMillis() + ".jpg");
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) return null;

            try (InputStream input = inputStream; OutputStream output = new FileOutputStream(destination)) {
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
        descriptionInput.setGravity(android.view.Gravity.TOP);
        layout.addView(descriptionInput);

        Button choosePhotoButton = new Button(this);
        choosePhotoButton.setText("CHOOSE PHOTO");
        layout.addView(choosePhotoButton);

        taskPhotoPreview = new ImageView(this);
        taskPhotoPreview.setVisibility(View.GONE);
        taskPhotoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);

        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 220
        );
        imageParams.topMargin = 12;
        layout.addView(taskPhotoPreview, imageParams);

        choosePhotoButton.setOnClickListener(v -> photoPicker.launch("image/*"));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Board Task")
                .setView(layout)
                .setPositiveButton("ADD TASK", null)
                .setNegativeButton("CANCEL", (d, which) -> taskPhotoPreview = null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String title = titleInput.getText().toString().trim();
                String description = descriptionInput.getText().toString().trim();

                if (title.isEmpty()) {
                    titleInput.setError("Title is required");
                    return;
                }

                BoardTask task = new BoardTask(
                        caseId, title, description, "Pending", "Medium",
                        selectedTaskPhotoPath, System.currentTimeMillis()
                );

                boardTaskViewModel.insert(task, () -> {
                    taskPhotoPreview = null;
                    loadData();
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

        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 220
        );
        imageParams.topMargin = 12;
        layout.addView(dialogPhotoPreview, imageParams);

        choosePhotoButton.setOnClickListener(v -> boardPhotoPicker.launch("image/*"));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Pin Photo to Board")
                .setView(layout)
                .setPositiveButton("PIN PHOTO", null)
                .setNegativeButton("CANCEL", (d, which) -> dialogPhotoPreview = null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (selectedBoardPhotoPath == null || selectedBoardPhotoPath.isEmpty()) {
                    Toast.makeText(this, "Please choose a photo first", Toast.LENGTH_SHORT).show();
                    return;
                }

                String caption = captionInput.getText().toString().trim();

                BoardPhoto photo = new BoardPhoto(
                        caseId, selectedBoardPhotoPath, caption, 0f, 0f, System.currentTimeMillis()
                );

                boardPhotoViewModel.insert(photo, () -> {
                    dialogPhotoPreview = null;
                    loadData();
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

        boardTaskViewModel.update(task, () -> loadData());
    }

    private void confirmDelete(BoardTask task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete task")
                .setMessage("Delete this task from the board?")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> {
                    boardTaskViewModel.delete(task, () -> {
                        loadData();
                        Toast.makeText(this, "Task deleted.", Toast.LENGTH_SHORT).show();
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
                    boardPhotoViewModel.delete(photo, () -> {
                        loadData();
                        Toast.makeText(this, "Photo removed.", Toast.LENGTH_SHORT).show();
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (caseId != -1 && boardTaskViewModel != null) {
            loadData();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
