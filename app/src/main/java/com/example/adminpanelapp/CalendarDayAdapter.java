package com.example.adminpanelapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CalendarDayAdapter extends RecyclerView.Adapter<CalendarDayAdapter.VH> {
    public interface OnDayClickListener {
        void onDayClick(CalendarDay day);
    }

    public static class CalendarDay {
        public final int dayOfMonth;
        public final boolean isSelected;

        public CalendarDay(int dayOfMonth, boolean isSelected) {
            this.dayOfMonth = dayOfMonth;
            this.isSelected = isSelected;
        }
    }

    private final List<CalendarDay> items;
    private final OnDayClickListener listener;

    public CalendarDayAdapter(List<CalendarDay> items, OnDayClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_day, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CalendarDay day = items.get(position);
        if (day.dayOfMonth == 0) {
            h.tvDay.setText("");
            h.tvDay.setBackgroundResource(R.drawable.bg_day_normal);
            h.itemView.setOnClickListener(null);
            return;
        }

        h.tvDay.setText(String.valueOf(day.dayOfMonth));
        h.tvDay.setBackgroundResource(day.isSelected ? R.drawable.bg_day_selected : R.drawable.bg_day_normal);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDayClick(day);
        });


    }
    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDay;
        VH(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDay);
        }
    }

}

