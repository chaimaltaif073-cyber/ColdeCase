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

public class EvidenceViewModel extends AndroidViewModel {

    private final EvidenceDao evidenceDao;
    private final MutableLiveData<List<Evidence>> evidenceListLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public EvidenceViewModel(@NonNull Application application) {
        super(application);
        evidenceDao = CaseDatabase.getDatabase(application).evidenceDao();
    }

    public LiveData<List<Evidence>> getEvidenceListLiveData() {
        return evidenceListLiveData;
    }

    public void loadEvidenceByCase(int caseId) {
        executor.execute(() -> {
            List<Evidence> list = evidenceDao.getEvidenceForCase(caseId);
            evidenceListLiveData.postValue(list);
        });
    }

    public void insert(Evidence item, Runnable onComplete) {
        executor.execute(() -> {
            evidenceDao.insert(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void update(Evidence item, Runnable onComplete) {
        executor.execute(() -> {
            evidenceDao.update(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void delete(Evidence item, Runnable onComplete) {
        executor.execute(() -> {
            evidenceDao.delete(item);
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
