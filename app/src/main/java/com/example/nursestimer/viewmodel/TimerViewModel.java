package com.example.nursestimer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.nursestimer.db.AppDatabase;
import com.example.nursestimer.db.TimerTemplateDao;
import com.example.nursestimer.model.ActiveTimer;
import com.example.nursestimer.model.TimerTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TimerViewModel extends AndroidViewModel {

    private TimerTemplateDao timerTemplateDao;
    private ExecutorService executorService;

    private MutableLiveData<List<TimerTemplate>> templates = new MutableLiveData<>();
    private MutableLiveData<List<ActiveTimer>> activeTimers = new MutableLiveData<>();

    public TimerViewModel(@NonNull Application application) {
        super(application);
        timerTemplateDao = AppDatabase.getDatabase(application).timerTemplateDao();
        executorService = Executors.newSingleThreadExecutor();
        loadTemplates();
        activeTimers.setValue(new ArrayList<>());
    }

    public LiveData<List<TimerTemplate>> getTemplates() {
        return templates;
    }

    public LiveData<List<ActiveTimer>> getActiveTimers() {
        return activeTimers;
    }

    public void loadTemplates() {
        executorService.execute(() -> {
            templates.postValue(timerTemplateDao.getAll());
        });
    }

    public void addTemplate(String testName, int duration) {
        executorService.execute(() -> {
            timerTemplateDao.insert(new TimerTemplate(testName, duration));
            loadTemplates();
        });
    }

    public void deleteTemplate(TimerTemplate template) {
        executorService.execute(() -> {
            timerTemplateDao.delete(template);
            loadTemplates();
        });
    }

    public void startNewTimer(String patientName, String testName, int durationInMinutes) {
        List<ActiveTimer> currentTimers = activeTimers.getValue();
        if (currentTimers != null) {
            currentTimers.add(new ActiveTimer(patientName, testName, durationInMinutes * 60 * 1000));
            activeTimers.postValue(currentTimers);
        }
    }
}
