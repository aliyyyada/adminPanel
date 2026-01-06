package com.example.adminpanelapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SlotAdapter extends RecyclerView.Adapter<SlotAdapter.VH>{
    public interface OnSlotClickListener{
        void onSlotClick(Slot slot, int position);
    }

    private final List<Slot> items;
    private final OnSlotClickListener listener;

    public SlotAdapter(List<Slot> items, OnSlotClickListener listener){
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_slot, parent, false);
        return new VH(v);
    }
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Slot s = items.get(position);

        h.tvTime.setText(s.start + " - " + s.end);
        h.tvSub.setText(s.isFree() ? "Свободно" : s.student);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSlotClick(s, position);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTime, tvSub;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvSlotTime);
            tvSub  = itemView.findViewById(R.id.tvSlotSub);
        }
    }


}
