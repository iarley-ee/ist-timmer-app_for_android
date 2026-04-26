package com.example.nursestimer.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.nursestimer.R;
import com.example.nursestimer.model.ActiveTimer;
import com.example.nursestimer.util.TimerAlarmScheduler;
import com.example.nursestimer.util.TimerPersistence;

import java.util.List;

public class TimerFinishedReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "timer_finished_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }

        String timerId = intent.getStringExtra(TimerAlarmScheduler.EXTRA_TIMER_ID);
        String patientName = intent.getStringExtra(TimerAlarmScheduler.EXTRA_PATIENT_NAME);
        String testName = intent.getStringExtra(TimerAlarmScheduler.EXTRA_TEST_NAME);

        if (timerId == null || timerId.isEmpty()) {
            return;
        }

        List<ActiveTimer> timers = TimerPersistence.loadActiveTimers(context.getApplicationContext());
        ActiveTimer target = null;
        long now = System.currentTimeMillis();

        for (ActiveTimer timer : timers) {
            if (timerId.equals(timer.timerId)) {
                target = timer;
                break;
            }
        }

        if (target == null) {
            return;
        }

        if (!target.isRunning && target.timeLeftInMillis == 0) {
            return;
        }

        if (target.endTimeInMillis > now + 1500) {
            return;
        }

        target.isRunning = false;
        target.timeLeftInMillis = 0;
        target.endTimeInMillis = 0;
        TimerPersistence.saveActiveTimers(context.getApplicationContext(), timers);

        playDefaultAlarmTone(context.getApplicationContext());

        createNotificationChannel(context);

        String title = context.getString(R.string.status_time_expired);
        String content = patientName + " - " + testName;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE);

        NotificationManagerCompat.from(context).notify(timerId.hashCode(), builder.build());
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Timers finalizados",
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription("Notificações quando os timers acabam");
        channel.enableVibration(true);

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private void playDefaultAlarmTone(Context context) {
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }

            if (alarmUri == null) {
                return;
            }

            Ringtone ringtone = RingtoneManager.getRingtone(context, alarmUri);
            if (ringtone != null) {
                ringtone.play();
            }
        } catch (Exception ignored) {
        }
    }
}
