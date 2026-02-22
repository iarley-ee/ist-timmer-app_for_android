package com.example.nursestimer.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "timer_templates")
public class TimerTemplate {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String testName;
    public int durationInMinutes;

    public TimerTemplate(String testName, int durationInMinutes) {
        this.testName = testName;
        this.durationInMinutes = durationInMinutes;
    }
}
