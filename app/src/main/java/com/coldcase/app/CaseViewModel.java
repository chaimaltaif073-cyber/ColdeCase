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

public class CaseViewModel extends AndroidViewModel {

    private final CaseDao caseDao;
    private final MutableLiveData<List<Case>> casesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Case> singleCaseLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public CaseViewModel(@NonNull Application application) {
        super(application);
        caseDao = CaseDatabase.getDatabase(application).caseDao();
    }

    public LiveData<List<Case>> getCasesLiveData() {
        return casesLiveData;
    }

    public LiveData<Case> getSingleCaseLiveData() {
        return singleCaseLiveData;
    }

    public void loadAllCases() {
        executor.execute(() -> {
            List<Case> list = caseDao.getAllCases();
            casesLiveData.postValue(list);
        });
    }

    public void loadCaseById(int caseId) {
        executor.execute(() -> {
            Case caseItem = caseDao.getCaseById(caseId);
            singleCaseLiveData.postValue(caseItem);
        });
    }

    public void insertCase(Case caseItem, Runnable onComplete) {
        executor.execute(() -> {
            caseDao.insert(caseItem);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void updateCase(Case caseItem, Runnable onComplete) {
        executor.execute(() -> {
            caseDao.update(caseItem);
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
