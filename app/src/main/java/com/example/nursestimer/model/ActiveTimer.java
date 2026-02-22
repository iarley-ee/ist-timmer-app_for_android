package com.example.nursestimer.model;

public class ActiveTimer {
    public String patientName;
    public String testName;
    public long durationInMillis;
    public boolean isRunning;
    public long timeLeftInMillis;

    public ActiveTimer(String patientName, String testName, long durationInMillis) {
        this.patientName = patientName;
        this.testName = testName;
        this.durationInMillis = durationInMillis;
        this.timeLeftInMillis = durationInMillis;
        this.isRunning = false;
    }
}
