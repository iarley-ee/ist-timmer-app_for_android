package com.example.nursestimer.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.nursestimer.model.ActiveTimer;
import com.example.nursestimer.receiver.TimerFinishedReceiver;

public final class TimerAlarmScheduler {

    public static final String EXTRA_TIMER_ID = "extra_timer_id";
    public static final String EXTRA_PATIENT_NAME = "extra_patient_name";
    public static final String EXTRA_TEST_NAME = "extra_test_name";

    private TimerAlarmScheduler() {
    }

    public static void scheduleTimerFinish(Context context, ActiveTimer timer) {
        if (context == null || timer == null || timer.timerId == null || timer.timerId.isEmpty()) {
            return;
        }

        long triggerAt = timer.endTimeInMillis;
        if (triggerAt <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = createPendingIntent(context, timer, PendingIntent.FLAG_UPDATE_CURRENT);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            }
        } catch (SecurityException ignored) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            }
        }
    }

    public static void cancelTimerFinish(Context context, ActiveTimer timer) {
        if (context == null || timer == null || timer.timerId == null || timer.timerId.isEmpty()) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = createPendingIntent(context, timer, PendingIntent.FLAG_NO_CREATE);
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static PendingIntent createPendingIntent(Context context, ActiveTimer timer, int baseFlag) {
        Intent intent = new Intent(context, TimerFinishedReceiver.class);
        intent.putExtra(EXTRA_TIMER_ID, timer.timerId);
        intent.putExtra(EXTRA_PATIENT_NAME, timer.patientName);
        intent.putExtra(EXTRA_TEST_NAME, timer.testName);

        int flags = baseFlag;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        return PendingIntent.getBroadcast(context, timer.timerId.hashCode(), intent, flags);
    }
}
