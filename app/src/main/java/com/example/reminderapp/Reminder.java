package com.example.reminderapp;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "reminders")
public class Reminder {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String title = "";

    public String note = "";
    public long triggerAtMillis;
    @NonNull
    public String category = "Personal";
    public boolean done;

    public Reminder() {}

    @Ignore
    public Reminder(@NonNull String title, String note, long triggerAtMillis, @NonNull String category, boolean done) {
        this.title = title;
        this.note = note;
        this.triggerAtMillis = triggerAtMillis;
        this.category = category;
        this.done = done;
    }
}