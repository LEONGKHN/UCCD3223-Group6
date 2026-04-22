package com.example.group6.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.group6.R;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.database.UserDatabaseHelper;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername;
    private SharedPreferences prefs;
    private DatabaseHelper dbHelper;
    private UserDatabaseHelper userDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String username = prefs.getString("current_username", "User");
        
        dbHelper = new DatabaseHelper(this, username);
        userDb = new UserDatabaseHelper(this);

        tvUsername = findViewById(R.id.tvProfileUsername);
        TextView tvTotalLogs = findViewById(R.id.tvTotalLogs);
        TextView tvStreak = findViewById(R.id.tvProfileStreak);

        tvUsername.setText(username);
        
        int totalLogs = dbHelper.getAllLogs().size();
        tvTotalLogs.setText(String.valueOf(totalLogs));
        
        int streak = dbHelper.getDailyStreak();
        tvStreak.setText(String.valueOf(streak));

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditDialog());
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Account Info");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        EditText etNewName = view.findViewById(R.id.etNewUsername);
        EditText etNewPassword = view.findViewById(R.id.etNewPassword);
        EditText etConfirmPassword = view.findViewById(R.id.etConfirmNewPassword);

        String currentName = prefs.getString("current_username", "");
        etNewName.setText(currentName);

        builder.setView(view);
        builder.setPositiveButton("Save Changes", (dialog, which) -> {
            String newName = etNewName.getText().toString().trim();
            String newPass = etNewPassword.getText().toString().trim();
            String confirmPass = etConfirmPassword.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update Username if changed
            if (!newName.equals(currentName)) {
                if (userDb.updateUsername(currentName, newName)) {
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("current_username", newName);
                    editor.apply();
                    tvUsername.setText(newName);
                    Toast.makeText(this, "Username updated!", Toast.LENGTH_SHORT).show();
                }
            }

            // Update Password if provided
            if (!newPass.isEmpty()) {
                if (newPass.equals(confirmPass)) {
                    if (userDb.updatePassword(newName, newPass)) {
                        Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
