package com.example.reminderapp;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements ReminderAdapter.Listener {
    private AppDatabase db;
    private ReminderAdapter adapter;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ActivityResultLauncher<String> notificationPermLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.get(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerReminders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReminderAdapter(this);
        recyclerView.setAdapter(adapter);

        db.reminderDao().getAll().observe(this, reminders -> adapter.submitList(reminders));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditReminderActivity.class)));

        notificationPermLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {}
        );
        askNotificationPermission();
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    public void onEdit(Reminder reminder) {
        Intent i = new Intent(this, AddEditReminderActivity.class);
        i.putExtra("id", reminder.id);
        startActivity(i);
    }

    @Override
    public void onDelete(Reminder reminder) {
        io.execute(() -> {
            AlarmScheduler.cancel(getApplicationContext(), reminder.id);
            db.reminderDao().delete(reminder);
        });
    }

    @Override
    public void onDoneChanged(Reminder reminder, boolean done) {
        reminder.done = done;
        io.execute(() -> {
            db.reminderDao().update(reminder);
            if (done) {
                AlarmScheduler.cancel(getApplicationContext(), reminder.id);
            } else {
                AlarmScheduler.schedule(getApplicationContext(), reminder);
            }
        });
    }
}