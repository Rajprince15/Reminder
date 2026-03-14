package com.example.reminderapp;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import java.util.List;

@Dao
public interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY triggerAtMillis ASC")
    LiveData<List<Reminder>> getAll();

    @Insert
    long insert(Reminder reminder);

    @Update
    void update(Reminder reminder);

    @Delete
    void delete(Reminder reminder);

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    Reminder getById(long id);

    @Query("SELECT * FROM reminders WHERE done = 0 AND triggerAtMillis > :now")
    List<Reminder> getPending(long now);
}