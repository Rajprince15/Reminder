package com.example.reminderapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditReminderActivity extends AppCompatActivity {
    private EditText etTitle, etNote;
    private Spinner spCategory;
    private Button btnDate, btnTime, btnSave;
    private final Calendar cal = Calendar.getInstance();
    private AppDatabase db;
    private Reminder editingReminder;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        db = AppDatabase.get(this);

        etTitle = findViewById(R.id.etTitle);
        etNote = findViewById(R.id.etNote);
        spCategory = findViewById(R.id.spCategory);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSave = findViewById(R.id.btnSave);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categories, android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        cal.add(Calendar.HOUR_OF_DAY, 1);
        renderDateTime();

        btnDate.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        cal.set(Calendar.YEAR, year);
                        cal.set(Calendar.MONTH, month);
                        cal.set(Calendar.DAY_OF_MONTH, day);
                        renderDateTime();
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        btnTime.setOnClickListener(v -> {
            TimePickerDialog tp = new TimePickerDialog(this,
                    (view, hour, minute) -> {
                        cal.set(Calendar.HOUR_OF_DAY, hour);
                        cal.set(Calendar.MINUTE, minute);
                        cal.set(Calendar.SECOND, 0);
                        renderDateTime();
                    },
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false);
            tp.show();
        });

        long id = getIntent().getLongExtra("id", -1);
        if (id != -1) {
            setTitle("Edit Reminder");
            io.execute(() -> {
                editingReminder = db.reminderDao().getById(id);
                if (editingReminder == null) return;
                runOnUiThread(() -> {
                    etTitle.setText(editingReminder.title);
                    etNote.setText(editingReminder.note);
                    cal.setTimeInMillis(editingReminder.triggerAtMillis);
                    renderDateTime();
                    setSpinnerValue(editingReminder.category);
                });
            });
        } else {
            setTitle("Add Reminder");
        }

        btnSave.setOnClickListener(v -> saveReminder());
    }

    private void setSpinnerValue(String value) {
        for (int i = 0; i < spCategory.getCount(); i++) {
            if (spCategory.getItemAtPosition(i).toString().equals(value)) {
                spCategory.setSelection(i);
                return;
            }
        }
    }

    private void renderDateTime() {
        String date = DateFormat.getDateInstance().format(cal.getTime());
        String time = DateFormat.getTimeInstance(DateFormat.SHORT).format(cal.getTime());
        btnDate.setText("Date: " + date);
        btnTime.setText("Time: " + time);
    }

    private void saveReminder() {
        String title = etTitle.getText().toString().trim();
        String note = etNote.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        long trigger = cal.getTimeInMillis();

        if (title.isEmpty()) {
            etTitle.setError("Title required");
            return;
        }

        io.execute(() -> {
            if (editingReminder != null) {
                editingReminder.title = title;
                editingReminder.note = note;
                editingReminder.category = category;
                editingReminder.triggerAtMillis = trigger;
                db.reminderDao().update(editingReminder);

                if (editingReminder.done) {
                    AlarmScheduler.cancel(getApplicationContext(), editingReminder.id);
                } else {
                    AlarmScheduler.schedule(getApplicationContext(), editingReminder);
                }
            } else {
                Reminder r = new Reminder(title, note, trigger, category, false);
                long id = db.reminderDao().insert(r);
                r.id = id;
                AlarmScheduler.schedule(getApplicationContext(), r);
            }
            runOnUiThread(this::finish);
        });
    }
}
