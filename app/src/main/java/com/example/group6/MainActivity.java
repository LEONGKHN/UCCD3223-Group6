package com.example.group6;

import android.Manifest;
import android.animation.Animator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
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
import com.example.group6.activities.WorkoutDetailActivity;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.database.HabitLog;
import com.example.group6.models.Workout;
import com.example.group6.network.ApiService;
import com.example.group6.network.RetrofitClient;
import com.example.group6.network.TipResponse;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private TextView tvWellnessTip, tvStreakCount, tvGoalProgress, tvProgressPercent;
    private TextView tvWaterCount, tvBreakCount, tvStretchCount, tvWorkoutCount;
    private TextView tvSuggestedWorkoutName;
    private TextView badge1, badge2, badge3;
    private ProgressBar mainProgressBar;
    private FrameLayout moodEffectOverlay;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String currentUsername;
    private Workout suggestedWorkout;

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
        moodEffectOverlay = findViewById(R.id.moodEffectOverlay);
        tvSuggestedWorkoutName = findViewById(R.id.tvSuggestedWorkoutName);
        
        tvWaterCount = findViewById(R.id.tvWaterCount);
        tvBreakCount = findViewById(R.id.tvBreakCount);
        tvStretchCount = findViewById(R.id.tvStretchCount);
        tvWorkoutCount = findViewById(R.id.tvWorkoutCount);
        
        badge1 = findViewById(R.id.badge1);
        badge2 = findViewById(R.id.badge2);
        badge3 = findViewById(R.id.badge3);

        setCardClickWithAnimation(findViewById(R.id.cardWater), "Water");
        setCardClickWithAnimation(findViewById(R.id.cardBreak), "Break");
        setCardClickWithAnimation(findViewById(R.id.cardStretch), "Stretch");
        setCardClickWithAnimation(findViewById(R.id.cardWorkout), "Workout");

        findViewById(R.id.btnMoodHappy).setOnClickListener(v -> { logMood("Happy"); showMoodEffect("Happy"); handleMoodRecommendation("Happy"); });
        findViewById(R.id.btnMoodFocused).setOnClickListener(v -> { logMood("Focused"); showMoodEffect("Focused"); handleMoodRecommendation("Focused"); });
        findViewById(R.id.btnMoodTired).setOnClickListener(v -> { logMood("Tired"); showMoodEffect("Tired"); handleMoodRecommendation("Tired"); });
        findViewById(R.id.btnMoodStressed).setOnClickListener(v -> { logMood("Stressed"); showMoodEffect("Stressed"); handleMoodRecommendation("Stressed"); });

        findViewById(R.id.btnGoToProgress).setOnClickListener(v -> startActivity(new Intent(this, ProgressActivity.class)));
        findViewById(R.id.btnGoToHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnGoToSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.btnWorkoutHub).setOnClickListener(v -> startActivity(new Intent(this, WorkoutActivity.class)));
        findViewById(R.id.btnGoToProfile).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.fabAIChat).setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/"));
            startActivity(browserIntent);
        });

        findViewById(R.id.cardWorkoutOfTheDay).setOnClickListener(v -> {
            if (suggestedWorkout != null) {
                Intent intent = new Intent(this, WorkoutDetailActivity.class);
                intent.putExtra("workout", suggestedWorkout);
                startActivity(intent);
            }
        });

        updateGreeting();
        updateSummary();
        loadWellnessTip();
        checkPermissions();
        
        // Initial random suggestion
        handleMoodRecommendation("Happy");
    }

    private void handleMoodRecommendation(String mood) {
        String msg = "";
        String workoutName = "";
        switch (mood) {
            case "Happy":
                msg = "Great! Let’s keep your energy going 💪";
                workoutName = "Morning Stretch";
                suggestedWorkout = new Workout("Morning Stretch", "Morning", "Full body activation.", 5, "Beginner", "1. Reach arms overhead\n2. Stretch left and right", "Increases blood flow", "🌅");
                break;
            case "Focused":
                msg = "Take a short break to stay sharp 👀";
                workoutName = "Eye Care Routine";
                suggestedWorkout = new Workout("Eye Care Routine", "Eye Care", "Reduce eye strain.", 2, "Easy", "1. Close eyes 10s\n2. Look left/right", "Vision health", "👁️");
                break;
            case "Tired":
                msg = "Let’s recharge your body ⚡";
                workoutName = "Deep Breathing";
                suggestedWorkout = new Workout("Deep Breathing", "Stress Relief", "Relax body.", 5, "Beginner", "1. Inhale 4s\n2. Hold 4s\n3. Exhale 6s", "Mental calm", "🌬️");
                break;
            case "Stressed":
                msg = "Time to relax and breathe 🧘";
                workoutName = "Box Breathing";
                suggestedWorkout = new Workout("Box Breathing", "Stress Relief", "Calm mind.", 2, "Easy", "1. Inhale 4s\n2. Hold 4s\n3. Exhale 4s", "Anxiety relief", "📦");
                break;
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        if (tvSuggestedWorkoutName != null) tvSuggestedWorkoutName.setText(workoutName);
        findViewById(R.id.main).performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }

    private void setCardClickWithAnimation(View card, String type) {
        card.setOnClickListener(v -> {
            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).setInterpolator(new OvershootInterpolator()).start();
                logHabit(type);
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            }).start();
        });
    }

    private void updateGreeting() {
        Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        String greeting = (hour < 12) ? "Good Morning" : (hour < 17) ? "Good Afternoon" : "Good Evening";
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) toolbar.setTitle(greeting + ", " + currentUsername);
    }

    private void showMoodEffect(String mood) {
        if (moodEffectOverlay == null) return;
        moodEffectOverlay.removeAllViews();
        moodEffectOverlay.setVisibility(View.VISIBLE);
        switch (mood) {
            case "Tired": for (int i = 0; i < 30; i++) createDrop(Color.parseColor("#4FC3F7"), false); break;
            case "Happy": for (int i = 0; i < 30; i++) createDrop(Color.parseColor("#FFEB3B"), true); break;
            case "Focused":
                View ring = new View(this); ring.setBackgroundResource(R.drawable.rounded_top_background);
                ring.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
                moodEffectOverlay.addView(ring, new FrameLayout.LayoutParams(200, 200, Gravity.CENTER));
                ring.animate().scaleX(12f).scaleY(12f).alpha(0f).setDuration(1000).start();
                break;
            case "Stressed":
                moodEffectOverlay.setBackgroundColor(Color.parseColor("#33FF0000"));
                moodEffectOverlay.postDelayed(() -> { moodEffectOverlay.setBackgroundColor(Color.TRANSPARENT); moodEffectOverlay.setVisibility(View.GONE); }, 400);
                return;
        }
        moodEffectOverlay.postDelayed(() -> { moodEffectOverlay.setVisibility(View.GONE); moodEffectOverlay.removeAllViews(); }, 2500);
    }

    private void createDrop(int color, boolean isConfetti) {
        Random random = new Random(); View drop = new View(this);
        int size = random.nextInt(20) + 10;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, isConfetti ? size : size * 2);
        params.leftMargin = random.nextInt(Math.max(moodEffectOverlay.getWidth(), 1000));
        params.topMargin = -100; drop.setLayoutParams(params); drop.setBackgroundColor(color);
        moodEffectOverlay.addView(drop);
        drop.animate().translationY(2500).setDuration(random.nextInt(1000) + 1000).setInterpolator(new AccelerateInterpolator()).start();
    }

    private void logMood(String mood) {
        dbHelper.addMoodLog(mood, new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()), new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
    }

    private void logHabit(String type) {
        dbHelper.addLog(type, new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()), new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
        updateSummary();
    }

    private void updateSummary() {
        int waterGoal = sharedPreferences.getInt("water_goal", 8);
        int breakGoal = sharedPreferences.getInt("break_goal", 3);
        int stretchGoal = sharedPreferences.getInt("stretch_goal", 2);
        int workoutGoal = sharedPreferences.getInt("workout_goal", 1);
        List<HabitLog> logs = dbHelper.getAllLogs();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int w = 0, b = 0, s = 0, wk = 0;
        for (HabitLog log : logs) {
            if (log.getLogDate().equals(today)) {
                switch (log.getActivityType()) {
                    case "Water": w++; break; case "Break": b++; break; case "Stretch": s++; break; case "Workout": wk++; break;
                }
            }
        }
        if (tvWaterCount != null) tvWaterCount.setText(w + " / " + waterGoal);
        if (tvBreakCount != null) tvBreakCount.setText(b + " / " + breakGoal);
        if (tvStretchCount != null) tvStretchCount.setText(s + " / " + stretchGoal);
        if (tvWorkoutCount != null) tvWorkoutCount.setText(wk + " / " + workoutGoal);
        int completed = Math.min(w, waterGoal) + Math.min(b, breakGoal) + Math.min(s, stretchGoal) + Math.min(wk, workoutGoal);
        int totalGoals = waterGoal + breakGoal + stretchGoal + workoutGoal;
        int percent = (totalGoals > 0) ? (completed * 100 / totalGoals) : 0;
        
        if (mainProgressBar != null) mainProgressBar.setProgress(percent);
        if (tvGoalProgress != null) tvGoalProgress.setText(percent + "%");
        if (tvProgressPercent != null) tvProgressPercent.setText(percent + "% Daily Goal Completed");

        int streak = dbHelper.getDailyStreak();
        if (tvStreakCount != null) tvStreakCount.setText(streak + " Days");
        if (badge1 != null && completed > 0) badge1.setAlpha(1.0f);
        if (badge2 != null && streak >= 3) badge2.setAlpha(1.0f);
        if (badge3 != null && w >= waterGoal) badge3.setAlpha(1.0f);
    }

    private void loadWellnessTip() {
        RetrofitClient.getClient().create(ApiService.class).getRandomTip().enqueue(new Callback<TipResponse>() {
            @Override
            public void onResponse(Call<TipResponse> call, Response<TipResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getSlip() != null)
                    tvWellnessTip.setText(response.body().getSlip().getAdvice());
            }
            @Override public void onFailure(Call<TipResponse> call, Throwable t) {}
        });
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
    }

    @Override protected void onResume() { super.onResume(); updateGreeting(); updateSummary(); }
}
