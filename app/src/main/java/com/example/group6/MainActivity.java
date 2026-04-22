package com.example.group6;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group6.activities.HistoryActivity;
import com.example.group6.activities.ProfileActivity;
import com.example.group6.activities.ProgressActivity;
import com.example.group6.activities.SettingsActivity;
import com.example.group6.activities.WorkoutActivity;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.database.HabitLog;
import com.example.group6.network.ApiService;
import com.example.group6.network.RetrofitClient;
import com.example.group6.network.TipResponse;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private TextView tvWellnessTip, tvStreakCount, tvGoalProgress, tvProgressPercent;
    private TextView tvWaterCount, tvBreakCount, tvStretchCount, tvWorkoutCount;
    private TextView badge1, badge2, badge3;
    private ProgressBar mainProgressBar;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sharedPreferences = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "User");
        dbHelper = new DatabaseHelper(this, currentUsername);

        tvWellnessTip = findViewById(R.id.tvWellnessTip);
        tvStreakCount = findViewById(R.id.tvStreakCount);
        tvGoalProgress = findViewById(R.id.tvGoalProgress);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        mainProgressBar = findViewById(R.id.mainProgressBar);
        
        tvWaterCount = findViewById(R.id.tvWaterCount);
        tvBreakCount = findViewById(R.id.tvBreakCount);
        tvStretchCount = findViewById(R.id.tvStretchCount);
        tvWorkoutCount = findViewById(R.id.tvWorkoutCount);
        
        badge1 = findViewById(R.id.badge1);
        badge2 = findViewById(R.id.badge2);
        badge3 = findViewById(R.id.badge3);

        findViewById(R.id.cardWater).setOnClickListener(v -> logHabit("Water"));
        findViewById(R.id.cardBreak).setOnClickListener(v -> logHabit("Break"));
        findViewById(R.id.cardStretch).setOnClickListener(v -> logHabit("Stretch"));
        findViewById(R.id.cardWorkout).setOnClickListener(v -> logHabit("Workout"));

        findViewById(R.id.btnMoodHappy).setOnClickListener(v -> logMood("Happy"));
        findViewById(R.id.btnMoodFocused).setOnClickListener(v -> logMood("Focused"));
        findViewById(R.id.btnMoodTired).setOnClickListener(v -> logMood("Tired"));
        findViewById(R.id.btnMoodStressed).setOnClickListener(v -> logMood("Stressed"));

        findViewById(R.id.btnGoToProgress).setOnClickListener(v -> startActivity(new Intent(this, ProgressActivity.class)));
        findViewById(R.id.btnGoToHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnGoToSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.btnWorkoutHub).setOnClickListener(v -> startActivity(new Intent(this, WorkoutActivity.class)));
        findViewById(R.id.btnGoToProfile).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        // AI Chatbot Logic: Link to external browser
        findViewById(R.id.fabAIChat).setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/"));
            startActivity(browserIntent);
        });

        updateSummary();
        loadWellnessTip();
        checkPermissions();
    }

    private void logMood(String mood) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        dbHelper.addMoodLog(mood, date, time);
        Toast.makeText(this, "Logged feeling: " + mood, Toast.LENGTH_SHORT).show();
    }

    private void logHabit(String type) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        dbHelper.addLog(type, date, time);
        Toast.makeText(this, type + " logged!", Toast.LENGTH_SHORT).show();
        updateSummary();
    }

    private void updateSummary() {
        int waterGoal = sharedPreferences.getInt("water_goal", 8);
        int breakGoal = sharedPreferences.getInt("break_goal", 3);
        int stretchGoal = sharedPreferences.getInt("stretch_goal", 2);
        int workoutGoal = sharedPreferences.getInt("workout_goal", 1);

        List<HabitLog> logs = dbHelper.getAllLogs();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        int water = 0, breaks = 0, stretches = 0, workouts = 0;
        for (HabitLog log : logs) {
            if (log.getLogDate().equals(today)) {
                switch (log.getActivityType()) {
                    case "Water": water++; break;
                    case "Break": breaks++; break;
                    case "Stretch": stretches++; break;
                    case "Workout": workouts++; break;
                }
            }
        }

        if (tvWaterCount != null) tvWaterCount.setText(String.format(Locale.getDefault(), "%d / %d", water, waterGoal));
        if (tvBreakCount != null) tvBreakCount.setText(String.format(Locale.getDefault(), "%d / %d", breaks, breakGoal));
        if (tvStretchCount != null) tvStretchCount.setText(String.format(Locale.getDefault(), "%d / %d", stretches, stretchGoal));
        if (tvWorkoutCount != null) tvWorkoutCount.setText(String.format(Locale.getDefault(), "%d / %d", workouts, workoutGoal));

        int totalGoals = waterGoal + breakGoal + stretchGoal + workoutGoal;
        int completed = Math.min(water, waterGoal) + Math.min(breaks, breakGoal) + 
                        Math.min(stretches, stretchGoal) + Math.min(workouts, workoutGoal);
        int percent = (totalGoals > 0) ? (completed * 100 / totalGoals) : 0;

        if (mainProgressBar != null) mainProgressBar.setProgress(percent);
        if (tvGoalProgress != null) tvGoalProgress.setText(percent + "%");
        if (tvProgressPercent != null) tvProgressPercent.setText(percent + "% Daily Goal Completed");

        int streak = dbHelper.getDailyStreak();
        if (tvStreakCount != null) tvStreakCount.setText(streak + " Days");

        if (badge1 != null && completed > 0) badge1.setAlpha(1.0f);
        if (badge2 != null && streak >= 3) badge2.setAlpha(1.0f);
        if (badge3 != null && water >= waterGoal) badge3.setAlpha(1.0f);
    }

    private void loadWellnessTip() {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getRandomTip().enqueue(new Callback<TipResponse>() {
            @Override
            public void onResponse(Call<TipResponse> call, Response<TipResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getSlip() != null) {
                    if (tvWellnessTip != null) tvWellnessTip.setText(response.body().getSlip().getAdvice());
                }
            }
            @Override
            public void onFailure(Call<TipResponse> call, Throwable t) {}
        });
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSummary();
    }
}
