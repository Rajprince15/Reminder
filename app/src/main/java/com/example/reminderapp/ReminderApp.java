package com.example.reminderapp;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;

public class ReminderApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        NotificationHelper.createChannel(this);
    }
}