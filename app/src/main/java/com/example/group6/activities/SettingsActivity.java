package com.example.group6.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.group6.R;
import com.example.group6.receivers.ReminderReceiver;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SettingsActivity extends AppCompatActivity {

    private TextInputEditText etWater, etBreak, etStretch, etWaterMsg;
    private RadioGroup rgTheme;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarSettings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sharedPreferences = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);

        etWater = findViewById(R.id.etWaterInterval);
        etWaterMsg = findViewById(R.id.etWaterMsg);
        etBreak = findViewById(R.id.etBreakInterval);
        etStretch = findViewById(R.id.etStretchInterval);
        
        rgTheme = findViewById(R.id.rgTheme);
        MaterialButton btnSave = findViewById(R.id.btnSaveSettings);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        loadSettings();

        btnSave.setOnClickListener(v -> saveSettings());
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> logout());
        }
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("is_logged_in", false);
        editor.apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadSettings() {
        etWater.setText(String.valueOf(sharedPreferences.getInt("water_interval", 60)));
        etWaterMsg.setText(sharedPreferences.getString("water_msg", "Time to drink some water!"));
        etBreak.setText(String.valueOf(sharedPreferences.getInt("break_interval", 120)));
        etStretch.setText(String.valueOf(sharedPreferences.getInt("stretch_interval", 180)));
        
        int theme = sharedPreferences.getInt("app_theme", 0);
        if (theme == 1) rgTheme.check(R.id.rbDark);
        else rgTheme.check(R.id.rbLight);
    }

    private void saveSettings() {
        try {
            if (etWater.getText() == null || etBreak.getText() == null || etStretch.getText() == null) {
                return;
            }

            int waterInt = Integer.parseInt(etWater.getText().toString());
            int breakInt = Integer.parseInt(etBreak.getText().toString());
            int stretchInt = Integer.parseInt(etStretch.getText().toString());

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("water_interval", waterInt);
            editor.putInt("break_interval", breakInt);
            editor.putInt("stretch_interval", stretchInt);
            editor.putString("water_msg", etWaterMsg.getText() != null ? etWaterMsg.getText().toString() : "Time to drink some water!");

            int selectedTheme = (rgTheme.getCheckedRadioButtonId() == R.id.rbDark) ? 1 : 0;
            editor.putInt("app_theme", selectedTheme);
            editor.apply();

            AppCompatDelegate.setDefaultNightMode(selectedTheme == 1 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

            scheduleAlarm("Water", waterInt, 1001);
            scheduleAlarm("Break", breakInt, 1002);
            scheduleAlarm("Stretch", stretchInt, 1003);

            Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Invalid input!", Toast.LENGTH_SHORT).show();
        }
    }

    private void scheduleAlarm(String type, int intervalMinutes, int requestCode) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("type", type);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long intervalMillis = intervalMinutes * 60 * 1000L;
        if (alarmManager != null) {
            alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + intervalMillis, intervalMillis, pendingIntent);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
