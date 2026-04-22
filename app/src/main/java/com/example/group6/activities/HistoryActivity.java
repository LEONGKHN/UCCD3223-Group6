package com.example.group6.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group6.R;
import com.example.group6.adapters.HistoryAdapter;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.database.HabitLog;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private DatabaseHelper dbHelper;
    private HistoryAdapter adapter;
    private List<HabitLog> logs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarHistory);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Activity Logs");
        }

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String currentUsername = prefs.getString("current_username", "default_user");

        rvHistory = findViewById(R.id.rvHistory);
        dbHelper = new DatabaseHelper(this, currentUsername);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        
        loadHistory();
        setupSwipeToDelete();
    }

    private void loadHistory() {
        logs = dbHelper.getAllLogs();
        adapter = new HistoryAdapter(logs);
        rvHistory.setAdapter(adapter);
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                HabitLog logToDelete = logs.get(position);
                
                dbHelper.deleteLog(logToDelete.getId());
                logs.remove(position);
                adapter.notifyItemRemoved(position);
                
                Toast.makeText(HistoryActivity.this, "Log deleted", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(rvHistory);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_clear_all) {
            showClearAllDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showClearAllDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All History")
                .setMessage("Are you sure you want to delete all activity logs? This cannot be undone.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    dbHelper.clearAllLogs();
                    loadHistory();
                    Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
