package com.example.nursestimer.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nursestimer.R;
import com.example.nursestimer.adapter.ActiveTimerAdapter;
import com.example.nursestimer.adapter.TimerTemplateAdapter;
import com.example.nursestimer.viewmodel.TimerViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private TimerViewModel timerViewModel;
    private TimerTemplateAdapter templateAdapter;
    private ActiveTimerAdapter activeTimerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        timerViewModel = new ViewModelProvider(this).get(TimerViewModel.class);

        setupTemplateRecyclerView();
        setupActiveTimerRecyclerView();

        FloatingActionButton addTemplateButton = findViewById(R.id.fab_add_timer);
        addTemplateButton.setOnClickListener(v -> showAddTemplateDialog());

        timerViewModel.getTemplates().observe(this, templates -> {
            templateAdapter.setTemplates(templates);
        });

        timerViewModel.getActiveTimers().observe(this, activeTimers -> {
            activeTimerAdapter.setActiveTimers(activeTimers);
        });
    }

    private void setupTemplateRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView_templates);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        templateAdapter = new TimerTemplateAdapter(this, timerViewModel);
        recyclerView.setAdapter(templateAdapter);
    }

    private void setupActiveTimerRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView_active_timers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        activeTimerAdapter = new ActiveTimerAdapter(this);
        recyclerView.setAdapter(activeTimerAdapter);
    }

    private void showAddTemplateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.title_add_test);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_template, null);
        builder.setView(view);

        EditText testNameEditText = view.findViewById(R.id.editText_test_name);
        EditText durationEditText = view.findViewById(R.id.editText_duration);

        builder.setPositiveButton(R.string.button_add, (dialog, which) -> {
            String testName = testNameEditText.getText().toString();
            int duration = Integer.parseInt(durationEditText.getText().toString());
            timerViewModel.addTemplate(testName, duration);
        });
        builder.setNegativeButton(R.string.button_cancel, null);
        builder.show();
    }
}
