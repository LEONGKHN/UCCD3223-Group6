package com.example.group6.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group6.R;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.models.Workout;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WorkoutActivity extends AppCompatActivity {

    private RecyclerView rvWorkouts;
    private WorkoutAdapter adapter;
    private List<Workout> allWorkouts;
    private List<Workout> filteredWorkouts;
    private DatabaseHelper dbHelper;
    private String currentCategory = "All";
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarWorkout);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String currentUsername = prefs.getString("current_username", "default_user");
        dbHelper = new DatabaseHelper(this, currentUsername);
        
        rvWorkouts = findViewById(R.id.rvWorkouts);
        rvWorkouts.setLayoutManager(new LinearLayoutManager(this));

        loadWorkouts();
        setupFilters();
        setupSearch();
    }

    private void loadWorkouts() {
        allWorkouts = new ArrayList<>();
        // 1-5
        allWorkouts.add(new Workout("Morning Stretch", "Morning", "Full body activation.", 5, "Beginner", "1. Reach both arms overhead\n2. Stretch left and right sides\n3. Bend forward and touch toes\n4. Roll shoulders slowly", "Increases blood flow", "🌅"));
        allWorkouts.add(new Workout("Neck & Shoulder Relief", "Posture", "Relieve neck tension.", 3, "Easy", "1. Tilt head left (10 sec)\n2. Tilt head right (10 sec)\n3. Roll shoulders forward 10 times\n4. Roll shoulders backward 10 times", "Reduces stiffness", "🦒"));
        allWorkouts.add(new Workout("Eye Care Routine", "Eye Care", "Reduce eye strain.", 2, "Easy", "1. Close eyes for 10 seconds\n2. Look left and right slowly\n3. Focus on a distant object\n4. Blink rapidly for 10 seconds", "Vision health", "👁️"));
        allWorkouts.add(new Workout("Deep Breathing", "Stress Relief", "Relax body.", 5, "Beginner", "1. Inhale slowly (4 sec)\n2. Hold breath (4 sec)\n3. Exhale slowly (6 sec)\n4. Repeat cycle", "Mental calm", "🌬️"));
        allWorkouts.add(new Workout("Full Body Light", "Morning", "Light full body workout.", 10, "Moderate", "1. Jumping jacks (1 min)\n2. Arm circles (1 min)\n3. Squats (1 min)\n4. Rest (30 sec)\n5. Repeat 2-3 rounds", "Strength", "🏃"));
        
        // 6-10
        allWorkouts.add(new Workout("Seated Back Stretch", "Desk", "Improve posture.", 2, "Easy", "1. Sit straight\n2. Twist body left (10 sec)\n3. Twist right (10 sec)\n4. Repeat", "Postural health", "🪑"));
        allWorkouts.add(new Workout("Wrist & Finger Stretch", "Desk", "Reduce typing strain.", 2, "Easy", "1. Extend arm forward\n2. Pull fingers back gently\n3. Hold 10 sec each hand\n4. Rotate wrists", "Pain relief", "⌨️"));
        allWorkouts.add(new Workout("Chair Squat", "Desk", "Strengthen legs.", 3, "Easy", "1. Stand in front of chair\n2. Lower body slowly\n3. Stand back up\n4. Repeat 10-15 times", "Leg strength", "💪"));
        allWorkouts.add(new Workout("Shoulder Roll Routine", "Desk", "Reduce stiffness.", 2, "Easy", "1. Roll shoulders forward (10 reps)\n2. Roll backward (10 reps)\n3. Relax arms", "Mobility", "🔄"));
        allWorkouts.add(new Workout("Standing Desk Stretch", "Desk", "Stretch after sitting.", 3, "Easy", "1. Reach arms overhead\n2. Stretch left/right\n3. Slight back bend\n4. Hold each 10 sec", "Flexibility", "👔"));
        
        // 11-15
        allWorkouts.add(new Workout("20-20-20 Eye Exercise", "Eye Care", "Eye protection.", 1, "Beginner", "1. Look at screen for 20 min\n2. Look at object 20 feet away\n3. Hold for 20 sec", "Strain relief", "🎯"));
        allWorkouts.add(new Workout("Blink Relax Routine", "Eye Care", "Moisturize eyes.", 1, "Easy", "1. Blink slowly 10 times\n2. Close eyes 5 sec\n3. Repeat", "Moisture", "✨"));
        allWorkouts.add(new Workout("Box Breathing", "Stress Relief", "Calm mind.", 2, "Easy", "1. Inhale 4 sec\n2. Hold 4 sec\n3. Exhale 4 sec\n4. Hold 4 sec", "Anxiety relief", "📦"));
        allWorkouts.add(new Workout("Quick Meditation", "Stress Relief", "Reduce stress.", 5, "Beginner", "1. Sit comfortably\n2. Close eyes\n3. Focus on breathing\n4. Clear thoughts", "Focus", "🧘"));
        allWorkouts.add(new Workout("3-Min Quick Workout", "Quick", "Boost energy.", 3, "Moderate", "1. Jumping jacks (30 sec)\n2. High knees (30 sec)\n3. Squats (30 sec)\n4. Repeat", "Metabolism", "⚡"));
        
        // 16-20
        allWorkouts.add(new Workout("Jumping Jack Routine", "Quick", "Cardio boost.", 2, "Easy", "1. Jump while spreading arms/legs\n2. Return to normal\n3. Repeat continuously", "Burn calories", "👟"));
        allWorkouts.add(new Workout("Light Cardio Burst", "Quick", "Increase heart rate.", 3, "Moderate", "1. March in place\n2. Add arm movement\n3. Increase speed gradually", "Cardio health", "🔥"));
        allWorkouts.add(new Workout("Neck Alignment Fix", "Posture", "Improve posture.", 2, "Easy", "1. Sit straight\n2. Pull chin slightly back\n3. Hold 10 sec\n4. Repeat", "Alignment", "📐"));
        allWorkouts.add(new Workout("Back Straight Routine", "Posture", "Correct posture.", 3, "Easy", "1. Sit upright\n2. Pull shoulders back\n3. Hold 15 sec\n4. Relax and repeat", "Posture fix", "📏"));
        allWorkouts.add(new Workout("Sitting Posture Reset", "Posture", "Reduce back pain.", 3, "Easy", "1. Adjust chair height\n2. Feet flat on floor\n3. Back straight\n4. Hold posture", "Back support", "💺"));

        filteredWorkouts = new ArrayList<>(allWorkouts);
        adapter = new WorkoutAdapter(filteredWorkouts);
        rvWorkouts.setAdapter(adapter);
    }

    private void setupFilters() {
        ChipGroup chipGroup = findViewById(R.id.chipGroupCategories);
        if (chipGroup != null) {
            chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.isEmpty()) return;
                int id = checkedIds.get(0);
                if (id == R.id.chipMorning) currentCategory = "Morning";
                else if (id == R.id.chipDesk) currentCategory = "Desk";
                else if (id == R.id.chipEye) currentCategory = "Eye Care";
                else if (id == R.id.chipStress) currentCategory = "Stress Relief";
                else if (id == R.id.chipQuick) currentCategory = "Quick";
                else if (id == R.id.chipPosture) currentCategory = "Posture";
                else currentCategory = "All";

                filterWorkouts();
            });
        }
    }

    private void setupSearch() {
        TextInputEditText etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentQuery = s.toString();
                    filterWorkouts();
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void filterWorkouts() {
        filteredWorkouts.clear();
        for (Workout w : allWorkouts) {
            boolean matchesCategory = currentCategory.equals("All") || w.getCategory().equals(currentCategory);
            boolean matchesQuery = currentQuery.isEmpty() || w.getName().toLowerCase().contains(currentQuery.toLowerCase());
            if (matchesCategory && matchesQuery) filteredWorkouts.add(w);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.ViewHolder> {
        private final List<Workout> list;
        WorkoutAdapter(List<Workout> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout_card, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Workout workout = list.get(position);
            holder.tvEmoji.setText(workout.getEmoji());
            holder.tvTitle.setText(workout.getName());
            holder.tvMeta.setText(String.format(Locale.getDefault(), "%d min • %s", workout.getDurationMinutes(), workout.getDifficulty()));
            holder.tvBenefit.setText(workout.getCategory());

            boolean isCompleted = dbHelper.hasLoggedToday(workout.getName());
            holder.btnFav.setImageResource(isCompleted ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            holder.btnFav.setColorFilter(ContextCompat.getColor(WorkoutActivity.this, isCompleted ? R.color.primary : R.color.text_secondary));

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(WorkoutActivity.this, WorkoutDetailActivity.class);
                intent.putExtra("workout", workout);
                startActivity(intent);
            });
            holder.btnFav.setClickable(false);
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvEmoji, tvTitle, tvMeta, tvBenefit;
            ImageButton btnFav;
            ViewHolder(View v) {
                super(v);
                tvEmoji = v.findViewById(R.id.tvWorkoutEmoji);
                tvTitle = v.findViewById(R.id.tvWorkoutTitle);
                tvMeta = v.findViewById(R.id.tvWorkoutMeta);
                tvBenefit = v.findViewById(R.id.tvBenefitTag);
                btnFav = v.findViewById(R.id.btnFavorite);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
