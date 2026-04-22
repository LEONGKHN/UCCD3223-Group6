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
        allWorkouts.add(new Workout("Morning Stretch", "Morning", "Start your day with energy.", 5, "Beginner", "1. Neck circles\n2. Arm reaches\n3. Side bends", "Increases blood flow and alertness", "🌅"));
        allWorkouts.add(new Workout("Neck & Shoulder Relief", "Desk", "Release tension from sitting.", 3, "Easy", "1. Shoulder shrugs\n2. Chin tucks\n3. Upper trap stretch", "Reduces stiffness and headaches", "👔"));
        allWorkouts.add(new Workout("Eye Care Routine", "Eye Care", "Reduce digital eye strain.", 2, "Easy", "1. 20-20-20 rule\n2. Eye rolling\n3. Palming", "Prevents eye fatigue", "👁️"));
        allWorkouts.add(new Workout("Deep Breathing", "Stress Relief", "Calm your nervous system.", 5, "Beginner", "1. Inhale for 4s\n2. Hold for 4s\n3. Exhale for 4s", "Lowers cortisol levels", "🌬️"));
        allWorkouts.add(new Workout("Full Body Light", "Morning", "Gentle movement for everyone.", 10, "Moderate", "1. Jumping jacks\n2. Squats\n3. Pushups", "Improves overall mobility", "🏃"));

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
            
            if (matchesCategory && matchesQuery) {
                filteredWorkouts.add(w);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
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
            
            if (isCompleted) {
                holder.btnFav.setColorFilter(ContextCompat.getColor(WorkoutActivity.this, R.color.primary));
            } else {
                holder.btnFav.setColorFilter(ContextCompat.getColor(WorkoutActivity.this, R.color.text_secondary));
            }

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
