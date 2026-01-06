package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class InstructorStudentListActivity extends AppCompatActivity {
    private RecyclerView rv;
    private StudentCardForInstructorAdapter adapter;
    private ArrayList<Student> students;
    private ImageView navStudents, navLessons, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intstructor_student_list);

        navStudents = findViewById(R.id.navStudents_SL_instructor);
        navLessons = findViewById(R.id.navLessons_SL_instructor);
        navProfile = findViewById(R.id.navProfile_SL_instructor);

        rv = findViewById(R.id.rvStudents_SL_instructor);
        rv.setLayoutManager(new LinearLayoutManager(this));
        students = getTestStudents();
        adapter = new StudentCardForInstructorAdapter(students);
        rv.setAdapter(adapter);

        navProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, InstructorProfileActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });

        navLessons.setOnClickListener(v -> {
            Intent i = new Intent(this, InstructorCalendarActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });
    }
    private ArrayList<Student> getTestStudents() {
        ArrayList<Student> list = new ArrayList<>();

        list.add(new Student("Иванов", "Иван", "Иванович", "79990001122" ,true, 42));
        list.add(new Student("Петров", "Пётр", "Петрович", "79990001122",false, 23));
        list.add(new Student("Смирнова", "Анна", "Олеговна", "79990001122", true, 10));


        return list;
    }
}