package com.example.group6.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.group6.utils.NotificationHelper;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("type");
        SharedPreferences prefs = context.getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE);
        
        String title = "Health Reminder";
        String message = "Don't forget to " + type + "!";
        
        if ("Water".equals(type)) {
            // Feature 7: Use Custom Reminder Message
            message = prefs.getString("water_msg", "Time to drink some water! Stay hydrated.");
        } else if ("Break".equals(type)) {
            message = "Time to take a quick break and rest your eyes.";
        } else if ("Stretch".equals(type)) {
            message = "Stand up and stretch for a minute!";
        }

        NotificationHelper.showNotification(context, title, message);
    }
}
