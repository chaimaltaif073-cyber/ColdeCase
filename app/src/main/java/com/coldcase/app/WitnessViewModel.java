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

public class WitnessViewModel extends AndroidViewModel {

    private final WitnessDao witnessDao;
    private final MutableLiveData<List<Witness>> witnessesListLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public WitnessViewModel(@NonNull Application application) {
        super(application);
        witnessDao = CaseDatabase.getDatabase(application).witnessDao();
    }

    public LiveData<List<Witness>> getWitnessesListLiveData() {
        return witnessesListLiveData;
    }

    public void loadWitnessesByCase(int caseId) {
        executor.execute(() -> {
            List<Witness> list = witnessDao.getWitnessesForCase(caseId);
            witnessesListLiveData.postValue(list);
        });
    }

    public void insert(Witness item, Runnable onComplete) {
        executor.execute(() -> {
            witnessDao.insert(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void update(Witness item, Runnable onComplete) {
        executor.execute(() -> {
            witnessDao.update(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void delete(Witness item, Runnable onComplete) {
        executor.execute(() -> {
            witnessDao.delete(item);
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
