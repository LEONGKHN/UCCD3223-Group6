package com.example.group6.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group6.R;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.models.Workout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WorkoutDetailActivity extends AppCompatActivity {

    private Workout workout;
    private TextView tvTimer;
    private MaterialButton btnStartTimer;
    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;
    private long timeLeftInMillis;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_detail);

        workout = (Workout) getIntent().getSerializableExtra("workout");
        if (workout == null) {
            finish();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String currentUsername = prefs.getString("current_username", "default_user");
        dbHelper = new DatabaseHelper(this, currentUsername);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        TextView tvEmoji = findViewById(R.id.tvDetailEmoji);
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        Chip chipDuration = findViewById(R.id.chipDuration);
        Chip chipDifficulty = findViewById(R.id.chipDifficulty);
        TextView tvBenefits = findViewById(R.id.tvDetailBenefits);
        TextView tvInstructions = findViewById(R.id.tvDetailInstructions);
        tvTimer = findViewById(R.id.tvTimer);
        btnStartTimer = findViewById(R.id.btnStartTimer);
        MaterialButton btnComplete = findViewById(R.id.btnMarkCompleted);

        tvEmoji.setText(workout.getEmoji());
        tvName.setText(workout.getName());
        tvCategory.setText(workout.getCategory().toUpperCase());
        chipDuration.setText(String.format(Locale.getDefault(), "%d min", workout.getDurationMinutes()));
        chipDifficulty.setText(workout.getDifficulty());
        tvBenefits.setText(workout.getBenefits());
        tvInstructions.setText(workout.getInstructions());

        timeLeftInMillis = workout.getDurationMinutes() * 60 * 1000L;
        updateCountDownText();

        btnStartTimer.setOnClickListener(v -> {
            if (isTimerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnComplete.setOnClickListener(v -> markAsCompleted());
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                btnStartTimer.setText("START TIMER");
                Toast.makeText(WorkoutDetailActivity.this, "Workout Finished!", Toast.LENGTH_SHORT).show();
            }
        }.start();

        isTimerRunning = true;
        btnStartTimer.setText("PAUSE TIMER");
    }

    private void pauseTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        isTimerRunning = false;
        btnStartTimer.setText("RESUME TIMER");
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    private void markAsCompleted() {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        
        // Log the SPECIFIC workout name so the star on the list page turns gold
        dbHelper.addLog(workout.getName(), date, time);
        
        // Also log it as a general "Workout" for overall progress stats
        dbHelper.addLog("Workout", date, time);
        
        Toast.makeText(this, "Great job! " + workout.getName() + " completed.", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
