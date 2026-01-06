package com.example.adminpanelapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentCardForInstructorAdapter extends RecyclerView.Adapter<StudentCardForInstructorAdapter.StudentViewHolder> {

    private List<Student> students;

    public StudentCardForInstructorAdapter(List<Student> students) {
        this.students = students;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_instructor, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);

        holder.tvName.setText(student.shortName());
        holder.tvPhone.setText(student.getPhone());
        holder.tvHours.setText(student.getHours() + "ч");
        holder.tvCategory.setText(student.getIsMkpp() ? "МКПП" : "АКПП");
    }
    @Override
    public int getItemCount() {
        return students.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvPhone, tvHours, tvCategory;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvHours = itemView.findViewById(R.id.tvHours);
            tvCategory = itemView.findViewById(R.id.tvCategory);
        }
    }

}

