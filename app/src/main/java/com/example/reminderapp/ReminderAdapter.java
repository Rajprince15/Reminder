package com.example.reminderapp;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.VH> {

    public interface Listener {
        void onEdit(Reminder reminder);
        void onDelete(Reminder reminder);
        void onDoneChanged(Reminder reminder, boolean done);
    }

    private final Listener listener;
    private List<Reminder> data = new ArrayList<>();

    public ReminderAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Reminder> list) {
        data = list == null ? new ArrayList<>() : list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Reminder r = data.get(position);
        h.tvTitle.setText(r.title);
        h.tvCategory.setText(r.category);
        h.tvTime.setText(DateFormat.getDateTimeInstance().format(new Date(r.triggerAtMillis)));
        h.tvNote.setText(r.note == null ? "" : r.note);
        h.cbDone.setChecked(r.done);

        if (r.done) {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        h.btnEdit.setOnClickListener(v -> listener.onEdit(r));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(r));
        h.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onDoneChanged(r, isChecked));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvTime, tvNote;
        CheckBox cbDone;
        ImageButton btnEdit, btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvNote = itemView.findViewById(R.id.tvNote);
            cbDone = itemView.findViewById(R.id.cbDone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}