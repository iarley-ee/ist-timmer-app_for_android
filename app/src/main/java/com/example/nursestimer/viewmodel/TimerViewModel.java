package com.example.nursestimer.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.nursestimer.db.AppDatabase;
import com.example.nursestimer.db.TimerTemplateDao;
import com.example.nursestimer.model.ActiveTimer;
import com.example.nursestimer.model.TimerTemplate;
import com.example.nursestimer.util.TimerAlarmScheduler;
import com.example.nursestimer.util.TimerPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TimerViewModel extends AndroidViewModel {

    private static final String TAG = "TimerViewModel";
    private TimerTemplateDao timerTemplateDao;
    private ExecutorService executorService;

    private MutableLiveData<List<TimerTemplate>> templates = new MutableLiveData<>();
    private MutableLiveData<List<ActiveTimer>> activeTimers = new MutableLiveData<>();

    public TimerViewModel(@NonNull Application application) {
        super(application);
        try {
            Log.d(TAG, "Inicializando TimerViewModel");
            timerTemplateDao = AppDatabase.getDatabase(application).timerTemplateDao();
            executorService = Executors.newSingleThreadExecutor();
            loadTemplates();
        } catch (Exception e) {
            Log.e(TAG, "Erro ao inicializar TimerViewModel: " + e.getMessage(), e);
            executorService = Executors.newSingleThreadExecutor();
            templates.setValue(new ArrayList<>());
        }
        List<ActiveTimer> restoredTimers = TimerPersistence.loadActiveTimers(application);
        reconcileTimersWithClock(restoredTimers);
        activeTimers.setValue(restoredTimers);
        rescheduleRunningTimers(restoredTimers);
    }

    public LiveData<List<TimerTemplate>> getTemplates() {
        return templates;
    }

    public LiveData<List<ActiveTimer>> getActiveTimers() {
        return activeTimers;
    }

    public void loadTemplates() {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Carregando templates");
                templates.postValue(timerTemplateDao.getAll());
            } catch (Exception e) {
                Log.e(TAG, "Erro ao carregar templates: " + e.getMessage(), e);
                templates.postValue(new ArrayList<>());
            }
        });
    }

    public void addTemplate(String testName, int duration) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Adicionando template: " + testName);
                timerTemplateDao.insert(new TimerTemplate(testName, duration));
                loadTemplates();
            } catch (Exception e) {
                Log.e(TAG, "Erro ao adicionar template: " + e.getMessage(), e);
            }
        });
    }

    public void deleteTemplate(TimerTemplate template) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Deletando template: " + template.testName);
                timerTemplateDao.delete(template);
                loadTemplates();
            } catch (Exception e) {
                Log.e(TAG, "Erro ao deletar template: " + e.getMessage(), e);
            }
        });
    }

    public void startNewTimer(String patientName, String testName, int durationInMinutes) {
        try {
            Log.d(TAG, "Adicionando timer parado para: " + patientName + " - " + testName);
            List<ActiveTimer> currentTimers = activeTimers.getValue();
            if (currentTimers == null) {
                currentTimers = new ArrayList<>();
            }

            List<ActiveTimer> updatedTimers = new ArrayList<>(currentTimers);
            ActiveTimer timer = new ActiveTimer(patientName, testName, durationInMinutes * 60 * 1000L);
            timer.isRunning = false;
            timer.endTimeInMillis = 0;
            timer.timeLeftInMillis = timer.durationInMillis;

            updatedTimers.add(timer);
            activeTimers.setValue(updatedTimers);
            TimerPersistence.saveActiveTimers(getApplication(), updatedTimers);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao iniciar timer: " + e.getMessage(), e);
        }
    }

    public void removeActiveTimer(ActiveTimer activeTimer, int position) {
        try {
            List<ActiveTimer> currentTimers = activeTimers.getValue();
            if (currentTimers == null || currentTimers.isEmpty()) {
                return;
            }

            List<ActiveTimer> updatedTimers = new ArrayList<>(currentTimers);
            if (position >= 0 && position < updatedTimers.size()) {
                ActiveTimer removed = updatedTimers.remove(position);
                TimerAlarmScheduler.cancelTimerFinish(getApplication(), removed);
            } else {
                TimerAlarmScheduler.cancelTimerFinish(getApplication(), activeTimer);
                updatedTimers.remove(activeTimer);
            }
            activeTimers.setValue(updatedTimers);
            TimerPersistence.saveActiveTimers(getApplication(), updatedTimers);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao remover timer: " + e.getMessage(), e);
        }
    }

    private void rescheduleRunningTimers(List<ActiveTimer> timers) {
        if (timers == null) {
            return;
        }
        for (ActiveTimer timer : timers) {
            if (timer.isRunning && timer.timeLeftInMillis > 0 && timer.endTimeInMillis > System.currentTimeMillis()) {
                TimerAlarmScheduler.scheduleTimerFinish(getApplication(), timer);
            }
        }
    }

    private void reconcileTimersWithClock(List<ActiveTimer> timers) {
        if (timers == null) {
            return;
        }
        long now = System.currentTimeMillis();
        for (ActiveTimer timer : timers) {
            if (!timer.isRunning) {
                continue;
            }

            if (timer.endTimeInMillis <= 0) {
                timer.endTimeInMillis = now + Math.max(0, timer.timeLeftInMillis);
            }

            long left = timer.endTimeInMillis - now;
            if (left <= 0) {
                timer.timeLeftInMillis = 0;
                timer.isRunning = false;
                timer.endTimeInMillis = 0;
            } else {
                timer.timeLeftInMillis = left;
            }
        }
    }
}
