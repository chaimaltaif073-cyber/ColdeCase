package com.coldcase.app;

import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityFinalCrimeBoardBinding;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class FinalCrimeBoardActivity extends BaseActivity {

    private ActivityFinalCrimeBoardBinding binding;
    private int caseId;

    private BoardTaskViewModel boardTaskViewModel;
    private BoardPhotoViewModel boardPhotoViewModel;

    private final List<View> cardViews = new ArrayList<>();

    private ScaleGestureDetector scaleGestureDetector;
    private float currentScale = 0.65f;

    private float dragStartRawX;
    private float dragStartRawY;
    private float dragStartViewX;
    private float dragStartViewY;

    private static final int PHOTO_WIDTH_DP = 220;
    private static final int PHOTO_HEIGHT_DP = 280;
    private static final int TASK_WIDTH_DP = 200;
    private static final int TASK_HEIGHT_DP = 180;

    private List<BoardPhoto> currentPhotos;
    private List<BoardTask> currentTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        binding = ActivityFinalCrimeBoardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        boardTaskViewModel = new ViewModelProvider(this).get(BoardTaskViewModel.class);
        boardPhotoViewModel = new ViewModelProvider(this).get(BoardPhotoViewModel.class);

        binding.finalBoardBackButton.setOnClickListener(v -> {
            saveAllCardPositions();
            finish();
        });

        binding.corkboardSurface.post(this::calculateInitialScale);
        setupZoom();

        boardPhotoViewModel.getPhotosListLiveData().observe(this, photos -> {
            currentPhotos = photos;
            populateCorkboard(currentPhotos, currentTasks);
        });

        boardTaskViewModel.getTasksListLiveData().observe(this, tasks -> {
            currentTasks = tasks;
            populateCorkboard(currentPhotos, currentTasks);
        });

        boardPhotoViewModel.loadPhotosForCase(caseId);
        boardTaskViewModel.loadTasksForCase(caseId);
    }

    private void calculateInitialScale() {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int boardWidth = dpToPx(2600);
        int boardHeight = dpToPx(1600);

        float scaleX = (float) screenWidth / boardWidth;
        float scaleY = (float) screenHeight / boardHeight;
        currentScale = Math.max(0.5f, Math.min(Math.min(scaleX, scaleY) * 1.15f, 0.85f));

        binding.corkboardSurface.setScaleX(currentScale);
        binding.corkboardSurface.setScaleY(currentScale);
        binding.corkboardSurface.setPivotX(0f);
        binding.corkboardSurface.setPivotY(0f);
    }

    private void setupZoom() {
        scaleGestureDetector = new ScaleGestureDetector(
                this,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        currentScale *= detector.getScaleFactor();
                        currentScale = Math.max(0.4f, Math.min(currentScale, 2.0f));
                        binding.corkboardSurface.setScaleX(currentScale);
                        binding.corkboardSurface.setScaleY(currentScale);
                        return true;
                    }
                }
        );

        binding.corkboardSurface.setOnTouchListener((view, event) -> {
            scaleGestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void populateCorkboard(List<BoardPhoto> photos, List<BoardTask> tasks) {
        binding.cardsContainer.removeAllViews();
        cardViews.clear();
        LayoutInflater inflater = LayoutInflater.from(this);

        List<Object> allItems = new ArrayList<>();
        if (photos != null) allItems.addAll(photos);
        if (tasks != null) allItems.addAll(tasks);

        if (allItems.isEmpty()) {
            return;
        }

        Random random = new Random(123);
        int boardWidth = 2200;
        int boardHeight = 1300;

        for (int i = 0; i < allItems.size(); i++) {
            Object item = allItems.get(i);
            View card;
            boolean isPhoto = item instanceof BoardPhoto;

            float posX;
            float posY;

            if (isPhoto) {
                BoardPhoto photo = (BoardPhoto) item;
                posX = photo.getPositionX();
                posY = photo.getPositionY();
            } else {
                BoardTask task = (BoardTask) item;
                posX = task.getPositionX();
                posY = task.getPositionY();
            }

            if (posX <= 0f && posY <= 0f) {
                posX = 150 + random.nextInt(Math.max(100, boardWidth - 400));
                posY = 150 + random.nextInt(Math.max(100, boardHeight - 350));
                saveItemPosition(item, posX, posY);
            }

            if (isPhoto) {
                BoardPhoto photo = (BoardPhoto) item;
                com.coldcase.app.databinding.ItemCorkPhotoBinding photoBinding =
                        com.coldcase.app.databinding.ItemCorkPhotoBinding.inflate(inflater, binding.cardsContainer, false);
                card = photoBinding.getRoot();

                String captionText = photo.getCaption();
                if (captionText == null || captionText.trim().isEmpty()) {
                    captionText = "Evidence Photo";
                }
                photoBinding.finalPhotoCaption.setText(captionText);

                String dateText = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        .format(new Date(photo.getCreatedAt()));
                photoBinding.finalPhotoDate.setText("LOGGED: " + dateText);

                photoBinding.finalPhotoImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                String path = photo.getImageUri();
                if (path != null && new File(path).exists()) {
                    photoBinding.finalPhotoImage.setImageURI(Uri.fromFile(new File(path)));
                } else {
                    photoBinding.finalPhotoImage.setImageDrawable(null);
                }
            } else {
                BoardTask task = (BoardTask) item;
                com.coldcase.app.databinding.ItemCorkNoteBinding noteBinding =
                        com.coldcase.app.databinding.ItemCorkNoteBinding.inflate(inflater, binding.cardsContainer, false);
                card = noteBinding.getRoot();

                String taskTitle = task.getTitle();
                noteBinding.finalTaskTitle.setText(taskTitle == null || taskTitle.trim().isEmpty() ? "Untitled task" : taskTitle);

                String taskDescription = task.getDescription();
                noteBinding.finalTaskDescription.setText(taskDescription == null ? "" : taskDescription);

                String taskStatus = task.getStatus();
                if (taskStatus == null) taskStatus = "Pending";
                noteBinding.finalTaskStatus.setText(taskStatus.toUpperCase(Locale.ROOT));
            }

            int width = dpToPx(isPhoto ? PHOTO_WIDTH_DP : TASK_WIDTH_DP);
            int height = dpToPx(isPhoto ? PHOTO_HEIGHT_DP : TASK_HEIGHT_DP);

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
            params.leftMargin = Math.round(posX);
            params.topMargin = Math.round(posY);
            card.setLayoutParams(params);

            float randomRotation = (random.nextFloat() - 0.5f) * 12f;
            card.setRotation(randomRotation);

            card.setTag(item);
            setupCardDragging(card, item);
            binding.cardsContainer.addView(card);
            cardViews.add(card);
        }

        binding.cardsContainer.setMinimumWidth(dpToPx(2600));
        binding.cardsContainer.setMinimumHeight(dpToPx(1600));
        binding.cardsContainer.post(this::updateThreads);
    }

    private void setupCardDragging(View card, Object item) {
        card.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (view.getParent() != null) {
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    dragStartRawX = event.getRawX();
                    dragStartRawY = event.getRawY();
                    dragStartViewX = view.getX();
                    dragStartViewY = view.getY();
                    view.bringToFront();
                    updateThreads();
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float deltaX = (event.getRawX() - dragStartRawX) / currentScale;
                    float deltaY = (event.getRawY() - dragStartRawY) / currentScale;
                    view.setX(dragStartViewX + deltaX);
                    view.setY(dragStartViewY + deltaY);
                    updateThreads();
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (view.getParent() != null) {
                        view.getParent().requestDisallowInterceptTouchEvent(false);
                    }
                    updateThreads();
                    saveItemPosition(item, view.getX(), view.getY());
                    return true;
            }
            return false;
        });
    }

    private void saveItemPosition(Object item, float x, float y) {
        if (item instanceof BoardPhoto) {
            BoardPhoto photo = (BoardPhoto) item;
            photo.setPositionX(x);
            photo.setPositionY(y);
            boardPhotoViewModel.update(photo, null);
        } else if (item instanceof BoardTask) {
            BoardTask task = (BoardTask) item;
            task.setPositionX(x);
            task.setPositionY(y);
            boardTaskViewModel.update(task, null);
        }
    }

    private void saveAllCardPositions() {
        if (cardViews.isEmpty()) return;
        for (View card : cardViews) {
            Object item = card.getTag();
            if (item != null) {
                float currentX = card.getX();
                float currentY = card.getY();
                saveItemPosition(item, currentX, currentY);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveAllCardPositions();
    }

    private void updateThreads() {
        if (cardViews.isEmpty() || binding.threadView == null) return;

        List<CrimeBoardThreadView.ThreadConnection> connections = new ArrayList<>();
        for (int i = 0; i < cardViews.size(); i++) {
            View first = cardViews.get(i);
            float x1 = first.getX() + dpToPx(11f);
            float y1 = first.getY() + dpToPx(11f);

            for (int j = i + 1; j < cardViews.size(); j++) {
                View second = cardViews.get(j);
                float x2 = second.getX() + dpToPx(11f);
                float y2 = second.getY() + dpToPx(11f);

                if (Math.abs(i - j) <= 2) {
                    int threadType = (i + j) % 3;
                    connections.add(new CrimeBoardThreadView.ThreadConnection(x1, y1, x2, y2, threadType));
                }
            }
        }

        binding.threadView.setConnections(connections);
        binding.threadView.invalidate();
    }

    private int dpToPx(float dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
