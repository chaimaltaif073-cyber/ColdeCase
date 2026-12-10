package com.coldcase.app;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BoardTaskViewModel extends AndroidViewModel {

    private final BoardTaskDao boardTaskDao;
    private final MutableLiveData<List<BoardTask>> tasksListLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BoardTaskViewModel(@NonNull Application application) {
        super(application);
        boardTaskDao = CaseDatabase.getDatabase(application).boardTaskDao();
    }

    public LiveData<List<BoardTask>> getTasksListLiveData() {
        return tasksListLiveData;
    }

    public void loadTasksForCase(int caseId) {
        executor.execute(() -> {
            List<BoardTask> list = boardTaskDao.getTasksForCase(caseId);
            tasksListLiveData.postValue(list);
        });
    }

    public void insert(BoardTask task, Runnable onComplete) {
        executor.execute(() -> {
            boardTaskDao.insert(task);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void update(BoardTask task, Runnable onComplete) {
        executor.execute(() -> {
            boardTaskDao.update(task);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void delete(BoardTask task, Runnable onComplete) {
        executor.execute(() -> {
            boardTaskDao.delete(task);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
