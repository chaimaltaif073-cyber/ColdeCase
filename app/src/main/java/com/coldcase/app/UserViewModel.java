package com.coldcase.app;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserViewModel extends AndroidViewModel {

    private final UserDao userDao;
    private final MutableLiveData<User> loggedInUserLiveData = new MutableLiveData<>();
    private final MutableLiveData<User> currentUserLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public UserViewModel(@NonNull Application application) {
        super(application);
        userDao = CaseDatabase.getDatabase(application).userDao();
    }

    public LiveData<User> getLoggedInUserLiveData() {
        return loggedInUserLiveData;
    }

    public LiveData<User> getCurrentUserLiveData() {
        return currentUserLiveData;
    }

    public void login(String matricule, String password) {
        executor.execute(() -> {
            User user = userDao.login(matricule, password);
            loggedInUserLiveData.postValue(user);
        });
    }

    public void loadUserByMatricule(String matricule) {
        executor.execute(() -> {
            User user = userDao.getUserByMatricule(matricule);
            currentUserLiveData.postValue(user);
        });
    }

    public void registerUser(User user, Runnable onComplete, Runnable onErrorAlreadyExists) {
        executor.execute(() -> {
            User existing = userDao.getUserByMatricule(user.getMatricule());
            if (existing != null) {
                if (onErrorAlreadyExists != null) {
                    mainHandler.post(onErrorAlreadyExists);
                }
            } else {
                userDao.insert(user);
                if (onComplete != null) {
                    mainHandler.post(onComplete);
                }
            }
        });
    }

    public void updateUser(User user, Runnable onComplete) {
        executor.execute(() -> {
            userDao.update(user);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void seedDefaultAgentIfEmpty() {
        executor.execute(() -> {
            if (userDao.getUserCount() == 0) {
                User defaultUser = new User("Agent Principal", "ADMIN", "123456", System.currentTimeMillis());
                userDao.insert(defaultUser);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
