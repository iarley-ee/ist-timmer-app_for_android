package com.example.nursestimer.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nursestimer.R;
import com.example.nursestimer.model.TimerTemplate;
import com.example.nursestimer.viewmodel.TimerViewModel;

import java.util.List;

public class TimerTemplateAdapter extends RecyclerView.Adapter<TimerTemplateAdapter.ViewHolder> {

    private List<TimerTemplate> templates;
    private Context context;
    private TimerViewModel viewModel;

    public TimerTemplateAdapter(Context context, TimerViewModel viewModel) {
        this.context = context;
        this.viewModel = viewModel;
    }

    public void setTemplates(List<TimerTemplate> templates) {
        this.templates = templates;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.template_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimerTemplate template = templates.get(position);
        holder.testName.setText(template.testName);
        holder.duration.setText(template.durationInMinutes + " min");

        holder.itemView.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Start Timer");
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_start_timer, null);
            builder.setView(dialogView);
            EditText patientNameEditText = dialogView.findViewById(R.id.editText_patient_name);

            builder.setPositiveButton("Start", (dialog, which) -> {
                String patientName = patientNameEditText.getText().toString();
                viewModel.startNewTimer(patientName, template.testName, template.durationInMinutes);
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        });

        holder.deleteButton.setOnClickListener(v -> {
            viewModel.deleteTemplate(template);
        });
    }

    @Override
    public int getItemCount() {
        return templates == null ? 0 : templates.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView testName;
        TextView duration;
        Button deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            testName = itemView.findViewById(R.id.textView_template_name);
            duration = itemView.findViewById(R.id.textView_template_duration);
            deleteButton = itemView.findViewById(R.id.button_delete_template);
        }
    }
}
