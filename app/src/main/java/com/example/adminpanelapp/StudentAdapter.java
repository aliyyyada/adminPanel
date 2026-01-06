package com.example.adminpanelapp;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
public class StudentAdapter extends  RecyclerView.Adapter<StudentAdapter.VH>{
    public interface OnStudentClick{
        void onClick(int position);
    }

    private final List<Student> data;
    private final OnStudentClick listener;

    public StudentAdapter(List<Student> data, OnStudentClick listener){
        this.data = data;
        this.listener = listener;
    }
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Student s = data.get(position);
        h.tvName.setText(s.shortName());
        h.tvInstructor.setText("Инструктор: " + s.instructor);

        // клик по всей карточке
        h.itemView.setOnClickListener(v -> listener.onClick(h.getBindingAdapterPosition()));

        // клик по кнопке "Редактировать"
        h.btnEdit.setOnClickListener(v -> listener.onClick(h.getBindingAdapterPosition()));
    }
    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvInstructor;
        Button btnEdit;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvInstructor = itemView.findViewById(R.id.tvInstructor);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }



}
