package com.example.nursestimer.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.nursestimer.model.TimerTemplate;

import java.util.List;

@Dao
public interface TimerTemplateDao {
    @Query("SELECT * FROM timer_templates")
    List<TimerTemplate> getAll();

    @Insert
    void insert(TimerTemplate timerTemplate);

    @Update
    void update(TimerTemplate timerTemplate);

    @Delete
    void delete(TimerTemplate timerTemplate);
}
