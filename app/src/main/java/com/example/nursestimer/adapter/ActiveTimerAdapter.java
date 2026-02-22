package com.example.nursestimer.adapter;

import android.content.Context;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nursestimer.R;
import com.example.nursestimer.model.ActiveTimer;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ActiveTimerAdapter extends RecyclerView.Adapter<ActiveTimerAdapter.ViewHolder> {

    private List<ActiveTimer> activeTimers;
    private Context context;
    private Map<ViewHolder, CountDownTimer> timerMap = new HashMap<>();

    public ActiveTimerAdapter(Context context) {
        this.context = context;
    }

    public void setActiveTimers(List<ActiveTimer> activeTimers) {
        this.activeTimers = activeTimers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.timer_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ActiveTimer activeTimer = activeTimers.get(position);
        holder.patientName.setText(activeTimer.patientName);
        holder.testName.setText(activeTimer.testName);

        if (timerMap.containsKey(holder)) {
            timerMap.get(holder).cancel();
        }

        updateCountdownText(holder, activeTimer.timeLeftInMillis);
        updateTotalTimeText(holder, activeTimer.durationInMillis);
        applyStatusStyles(holder, activeTimer);

        holder.startStopButton.setOnClickListener(v -> {
            if (activeTimer.isRunning) {
                activeTimer.isRunning = false;
                holder.startStopButton.setText(R.string.button_start);
                if (timerMap.containsKey(holder)) {
                    timerMap.get(holder).cancel();
                }
            } else {
                activeTimer.isRunning = true;
                holder.startStopButton.setText(R.string.button_pause);
                CountDownTimer countDownTimer = new CountDownTimer(activeTimer.timeLeftInMillis, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        activeTimer.timeLeftInMillis = millisUntilFinished;
                        updateCountdownText(holder, millisUntilFinished);
                    }

                    @Override
                    public void onFinish() {
                        activeTimer.timeLeftInMillis = 0;
                        activeTimer.isRunning = false;
                        updateCountdownText(holder, 0);
                        applyStatusStyles(holder, activeTimer);
                        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
                        if (vibrator != null) {
                            vibrator.vibrate(500);
                        }
                        MediaPlayer.create(context, R.raw.notification_sound).start();
                    }
                }.start();
                timerMap.put(holder, countDownTimer);
            }
            applyStatusStyles(holder, activeTimer);
        });

        holder.resetButton.setOnClickListener(v -> {
            if (timerMap.containsKey(holder)) {
                timerMap.get(holder).cancel();
                timerMap.remove(holder);
            }
            activeTimer.isRunning = false;
            activeTimer.timeLeftInMillis = activeTimer.durationInMillis;
            updateCountdownText(holder, activeTimer.timeLeftInMillis);
            applyStatusStyles(holder, activeTimer);
        });
    }

    private void updateCountdownText(ViewHolder holder, long timeLeftInMillis) {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        holder.countdown.setText(timeLeftFormatted);
    }

    private void updateTotalTimeText(ViewHolder holder, long totalMillis) {
        int minutes = (int) (totalMillis / 1000) / 60;
        int seconds = (int) (totalMillis / 1000) % 60;
        String totalFormatted = String.format(Locale.getDefault(), "/ %02d:%02d MIN", minutes, seconds);
        holder.totalTime.setText(totalFormatted);
    }

    private void applyStatusStyles(ViewHolder holder, ActiveTimer activeTimer) {
        int backgroundColor;
        int statusTextId;
        if (activeTimer.timeLeftInMillis == 0) {
            backgroundColor = ContextCompat.getColor(context, R.color.colorTimerExpired);
            statusTextId = R.string.status_time_expired;
            holder.startStopButton.setText(R.string.button_start);
        } else if (activeTimer.isRunning) {
            backgroundColor = ContextCompat.getColor(context, R.color.colorTimerActive);
            statusTextId = R.string.status_running;
            holder.startStopButton.setText(R.string.button_pause);
        } else {
            backgroundColor = ContextCompat.getColor(context, R.color.colorTimerReady);
            statusTextId = R.string.status_ready;
            holder.startStopButton.setText(R.string.button_start);
        }
        holder.background.setBackgroundColor(backgroundColor);
        holder.status.setText(statusTextId);
    }

    @Override
    public int getItemCount() {
        return activeTimers == null ? 0 : activeTimers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView patientName;
        TextView testName;
        TextView countdown;
        TextView totalTime;
        TextView status;
        Button startStopButton;
        Button resetButton;
        LinearLayout background;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            patientName = itemView.findViewById(R.id.textView_patient_name);
            testName = itemView.findViewById(R.id.textView_test_name);
            countdown = itemView.findViewById(R.id.textView_countdown);
            totalTime = itemView.findViewById(R.id.textView_total_time);
            status = itemView.findViewById(R.id.textView_status);
            startStopButton = itemView.findViewById(R.id.button_start_stop);
            resetButton = itemView.findViewById(R.id.button_reset);
            background = itemView.findViewById(R.id.card_view_background);
        }
    }
}
