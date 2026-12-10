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

public class SuspectViewModel extends AndroidViewModel {

    private final SuspectDao suspectDao;
    private final MutableLiveData<List<Suspect>> suspectsListLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public SuspectViewModel(@NonNull Application application) {
        super(application);
        suspectDao = CaseDatabase.getDatabase(application).suspectDao();
    }

    public LiveData<List<Suspect>> getSuspectsListLiveData() {
        return suspectsListLiveData;
    }

    public void loadSuspectsByCase(int caseId) {
        executor.execute(() -> {
            List<Suspect> list = suspectDao.getSuspectsForCase(caseId);
            suspectsListLiveData.postValue(list);
        });
    }

    public void insert(Suspect item, Runnable onComplete) {
        executor.execute(() -> {
            suspectDao.insert(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void update(Suspect item, Runnable onComplete) {
        executor.execute(() -> {
            suspectDao.update(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void delete(Suspect item, Runnable onComplete) {
        executor.execute(() -> {
            suspectDao.delete(item);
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
