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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FinalCrimeBoardActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int caseId;

    private FrameLayout corkboardSurface;
    private FrameLayout cardsContainer;
    private CrimeBoardThreadView threadView;
    private final List<View> cardViews = new ArrayList<>();

    private ScaleGestureDetector scaleGestureDetector;
    private float currentScale = 0.65f; // Automatic initial zoom-out (camera view from a distance)

    private float dragStartRawX;
    private float dragStartRawY;
    private float dragStartViewX;
    private float dragStartViewY;

    private static final int PHOTO_WIDTH_DP = 220;
    private static final int PHOTO_HEIGHT_DP = 280;
    private static final int TASK_WIDTH_DP = 200;
    private static final int TASK_HEIGHT_DP = 180;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_final_crime_board);

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        if (caseId == -1) {
            Toast.makeText(this, "Invalid case identifier.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        corkboardSurface = findViewById(R.id.corkboardSurface);
        cardsContainer = findViewById(R.id.cardsContainer);
        threadView = findViewById(R.id.threadView);

        findViewById(R.id.finalBoardBackButton)
                .setOnClickListener(v -> {
                    saveAllCardPositions();
                    finish();
                });

        // Calculate initial zoom-out scale based on screen dimensions and board dimensions
        corkboardSurface.post(this::calculateInitialScale);

        setupZoom();
        loadBoardData();
    }

    private void calculateInitialScale() {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int boardWidth = dpToPx(2600);
        int boardHeight = dpToPx(1600);

        float scaleX = (float) screenWidth / boardWidth;
        float scaleY = (float) screenHeight / boardHeight;
        currentScale = Math.max(0.5f, Math.min(Math.min(scaleX, scaleY) * 1.15f, 0.85f));

        corkboardSurface.setScaleX(currentScale);
        corkboardSurface.setScaleY(currentScale);
        corkboardSurface.setPivotX(0f);
        corkboardSurface.setPivotY(0f);
    }

    private void setupZoom() {
        scaleGestureDetector = new ScaleGestureDetector(
                this,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        currentScale *= detector.getScaleFactor();
                        currentScale = Math.max(0.4f, Math.min(currentScale, 2.0f));
                        corkboardSurface.setScaleX(currentScale);
                        corkboardSurface.setScaleY(currentScale);
                        return true;
                    }
                }
        );

        corkboardSurface.setOnTouchListener((view, event) -> {
            scaleGestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void loadBoardData() {
        executor.execute(() -> {
            CaseDatabase database = CaseDatabase.getDatabase(getApplicationContext());
            List<BoardPhoto> photos = database.boardPhotoDao().getPhotosForCase(caseId);
            List<BoardTask> tasks = database.boardTaskDao().getTasksForCase(caseId);

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                populateCorkboard(photos, tasks);
            });
        });
    }

    private void populateCorkboard(List<BoardPhoto> photos, List<BoardTask> tasks) {
        cardsContainer.removeAllViews();
        cardViews.clear();
        LayoutInflater inflater = LayoutInflater.from(this);

        List<Object> allItems = new ArrayList<>();
        if (photos != null) allItems.addAll(photos);
        if (tasks != null) allItems.addAll(tasks);

        if (allItems.isEmpty()) {
            Toast.makeText(this, "No photos or tasks available on board.", Toast.LENGTH_SHORT).show();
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
                card = inflater.inflate(R.layout.item_cork_photo, cardsContainer, false);

                ImageView image = card.findViewById(R.id.finalPhotoImage);
                TextView caption = card.findViewById(R.id.finalPhotoCaption);
                TextView date = card.findViewById(R.id.finalPhotoDate);

                String captionText = photo.getCaption();
                if (captionText == null || captionText.trim().isEmpty()) {
                    captionText = "Evidence Photo";
                }
                caption.setText(captionText);

                String dateText = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        .format(new Date(photo.getCreatedAt()));
                date.setText("LOGGED: " + dateText);

                image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                String path = photo.getImageUri();
                if (path != null && new File(path).exists()) {
                    image.setImageURI(Uri.fromFile(new File(path)));
                } else {
                    image.setImageDrawable(null);
                }
            } else {
                BoardTask task = (BoardTask) item;
                card = inflater.inflate(R.layout.item_cork_note, cardsContainer, false);

                TextView title = card.findViewById(R.id.finalTaskTitle);
                TextView description = card.findViewById(R.id.finalTaskDescription);
                TextView status = card.findViewById(R.id.finalTaskStatus);

                String taskTitle = task.getTitle();
                title.setText(taskTitle == null || taskTitle.trim().isEmpty() ? "Untitled task" : taskTitle);

                String taskDescription = task.getDescription();
                description.setText(taskDescription == null ? "" : taskDescription);

                String taskStatus = task.getStatus();
                if (taskStatus == null) taskStatus = "Pending";
                status.setText(taskStatus.toUpperCase(Locale.ROOT));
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
            cardsContainer.addView(card);
            cardViews.add(card);
        }

        cardsContainer.setMinimumWidth(dpToPx(2600));
        cardsContainer.setMinimumHeight(dpToPx(1600));
        cardsContainer.post(this::updateThreads);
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
        executor.execute(() -> {
            CaseDatabase database = CaseDatabase.getDatabase(getApplicationContext());
            if (item instanceof BoardPhoto) {
                BoardPhoto photo = (BoardPhoto) item;
                photo.setPositionX(x);
                photo.setPositionY(y);
                database.boardPhotoDao().update(photo);
            } else if (item instanceof BoardTask) {
                BoardTask task = (BoardTask) item;
                task.setPositionX(x);
                task.setPositionY(y);
                database.boardTaskDao().update(task);
            }
        });
    }

    private void saveAllCardPositions() {
        if (cardViews.isEmpty()) return;
        List<Object> itemsToUpdate = new ArrayList<>();
        for (View card : cardViews) {
            Object item = card.getTag();
            if (item != null) {
                float currentX = card.getX();
                float currentY = card.getY();
                if (item instanceof BoardPhoto) {
                    BoardPhoto photo = (BoardPhoto) item;
                    photo.setPositionX(currentX);
                    photo.setPositionY(currentY);
                    itemsToUpdate.add(photo);
                } else if (item instanceof BoardTask) {
                    BoardTask task = (BoardTask) item;
                    task.setPositionX(currentX);
                    task.setPositionY(currentY);
                    itemsToUpdate.add(task);
                }
            }
        }

        if (!itemsToUpdate.isEmpty()) {
            executor.execute(() -> {
                CaseDatabase database = CaseDatabase.getDatabase(getApplicationContext());
                for (Object item : itemsToUpdate) {
                    if (item instanceof BoardPhoto) {
                        database.boardPhotoDao().update((BoardPhoto) item);
                    } else if (item instanceof BoardTask) {
                        database.boardTaskDao().update((BoardTask) item);
                    }
                }
            });
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveAllCardPositions();
    }

    private void updateThreads() {
        if (cardViews.isEmpty() || threadView == null) return;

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
                    int threadType = (i + j) % 3; // 0: red, 1: cyan, 2: purple
                    connections.add(new CrimeBoardThreadView.ThreadConnection(x1, y1, x2, y2, threadType));
                }
            }
        }

        threadView.setConnections(connections);
        threadView.invalidate();
    }

    private int dpToPx(float dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
