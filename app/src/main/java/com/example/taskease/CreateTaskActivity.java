package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CreateTaskActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_task);

        // this is for keeping the screen clear of the status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // this is for the bottom navigation bar
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home)
                startActivity(new Intent(CreateTaskActivity.this, MainActivity.class));
            else if (id == R.id.nav_focus)
                startActivity(new Intent(CreateTaskActivity.this, FocusActivity.class));
            else if (id == R.id.nav_insights)
                startActivity(new Intent(CreateTaskActivity.this, InsightsActivity.class));
            else if (id == R.id.nav_automate)
                startActivity(new Intent(CreateTaskActivity.this, SettingsActivity.class));
            else if (id == R.id.nav_profile)
                startActivity(new Intent(CreateTaskActivity.this, ProfileActivity.class));
            return true;
        });

        // this is for the quick duration chips that fill in the duration box
        TextInputEditText durationInput = findViewById(R.id.etDuration);
        setDurationChipListener(R.id.chip15Min, "15", durationInput);
        setDurationChipListener(R.id.chip30Min, "30", durationInput);
        setDurationChipListener(R.id.chip45Min, "45", durationInput);
        setDurationChipListener(R.id.chip60Min, "60", durationInput);

        // this is for the Create Task button
        findViewById(R.id.btnCreateTask).setOnClickListener(v -> validateTask());
    }

    // this is for making a chip put its minutes into the duration box when tapped
    private void setDurationChipListener(int chipId, String duration, TextInputEditText durationInput) {
        Chip chip = findViewById(chipId);
        chip.setOnClickListener(v -> durationInput.setText(duration));
    }

    // this is for checking the form and saving the task to Firebase
    private void validateTask() {
        TextInputLayout titleLayout = findViewById(R.id.taskTitleLayout);
        TextInputEditText titleInput = findViewById(R.id.etTaskTitle);
        TextInputLayout durationLayout = findViewById(R.id.durationInputLayout);
        TextInputEditText durationInput = findViewById(R.id.etDuration);

        // this is for making sure the task has a name
        String title = titleInput.getText() == null ? "" : titleInput.getText().toString().trim();
        if (title.isEmpty()) {
            titleLayout.setError("Add a task name");
            titleInput.requestFocus();
            return;
        }
        titleLayout.setError(null);

        // this is for making sure the duration is a number of at least 1 minute
        String durationText = durationInput.getText() == null ? "" : durationInput.getText().toString().trim();
        int duration;
        try {
            duration = Integer.parseInt(durationText);
        } catch (NumberFormatException e) {
            durationLayout.setError("Enter a duration in minutes");
            durationInput.requestFocus();
            return;
        }
        if (duration <= 0) {
            durationLayout.setError("Duration must be at least 1 minute");
            durationInput.requestFocus();
            return;
        }
        durationLayout.setError(null);

        // this is for making sure a priority and an energy level are picked
        RadioGroup priorityGroup = findViewById(R.id.priorityGroup);
        RadioGroup energyGroup = findViewById(R.id.energyGroup);
        if (priorityGroup.getCheckedRadioButtonId() == -1 || energyGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Choose a priority and energy level", Toast.LENGTH_SHORT).show();
            return;
        }

        // this is for turning the picked priority into text
        String priority = "Medium";
        int pid = priorityGroup.getCheckedRadioButtonId();
        if (pid == R.id.radioPriorityLow) priority = "Low";
        else if (pid == R.id.radioPriorityHigh) priority = "High";

        // this is for turning the picked energy level into text
        String energy = "Moderate";
        int eid = energyGroup.getCheckedRadioButtonId();
        if (eid == R.id.radioEnergyLow) energy = "Light";
        else if (eid == R.id.radioEnergyHigh) energy = "High";

        // this is for getting the picked category (Academic if none is picked)
        String category = "Academic";
        ChipGroup categoryGroup = findViewById(R.id.categoryGroup);
        Chip picked = findViewById(categoryGroup.getCheckedChipId());
        if (picked != null) category = picked.getText().toString();

        // this is for saving the task and going back to the Dashboard
        TaskItem task = new TaskItem(title, duration, priority, energy, category);
        DBManager.getInstance().addTask(task, (ok, msg) -> {
            Toast.makeText(CreateTaskActivity.this, msg, Toast.LENGTH_SHORT).show();
            if (ok) finish();
        });
    }
}