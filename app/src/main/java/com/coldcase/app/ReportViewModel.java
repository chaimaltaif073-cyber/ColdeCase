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

public class ReportViewModel extends AndroidViewModel {

    private final ReportDao reportDao;
    private final MutableLiveData<List<Report>> reportsListLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public ReportViewModel(@NonNull Application application) {
        super(application);
        reportDao = CaseDatabase.getDatabase(application).reportDao();
    }

    public LiveData<List<Report>> getReportsListLiveData() {
        return reportsListLiveData;
    }

    public void loadReportsByCase(int caseId) {
        executor.execute(() -> {
            List<Report> list = reportDao.getReportsForCase(caseId);
            reportsListLiveData.postValue(list);
        });
    }

    public void insert(Report item, Runnable onComplete) {
        executor.execute(() -> {
            reportDao.insert(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void update(Report item, Runnable onComplete) {
        executor.execute(() -> {
            reportDao.update(item);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void delete(Report item, Runnable onComplete) {
        executor.execute(() -> {
            reportDao.delete(item);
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
