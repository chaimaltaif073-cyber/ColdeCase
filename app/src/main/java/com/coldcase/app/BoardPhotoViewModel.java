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

public class BoardPhotoViewModel extends AndroidViewModel {

    private final BoardPhotoDao boardPhotoDao;
    private final MutableLiveData<List<BoardPhoto>> photosListLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BoardPhotoViewModel(@NonNull Application application) {
        super(application);
        boardPhotoDao = CaseDatabase.getDatabase(application).boardPhotoDao();
    }

    public LiveData<List<BoardPhoto>> getPhotosListLiveData() {
        return photosListLiveData;
    }

    public void loadPhotosForCase(int caseId) {
        executor.execute(() -> {
            List<BoardPhoto> list = boardPhotoDao.getPhotosForCase(caseId);
            photosListLiveData.postValue(list);
        });
    }

    public void insert(BoardPhoto photo, Runnable onComplete) {
        executor.execute(() -> {
            boardPhotoDao.insert(photo);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void update(BoardPhoto photo, Runnable onComplete) {
        executor.execute(() -> {
            boardPhotoDao.update(photo);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void delete(BoardPhoto photo, Runnable onComplete) {
        executor.execute(() -> {
            boardPhotoDao.delete(photo);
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
