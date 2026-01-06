package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class InstructorProfileActivity extends AppCompatActivity {

    private View overlay;
    private View dim, card;
    private ImageView btnEdit;
    private Button btnExit, btnCancel, btnSave;
    private TextView tvName, tvCarInfo;
    private EditText etCar, etCarColor, etCarPlate;

    private ImageView navStudents, navLessons, navProfile;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_instructor_profile);

        overlay = findViewById(R.id.overlayEditCar_instructorProfile);
        dim = findViewById(R.id.dimView_instructorProfile);
        card = findViewById(R.id.cardEditCar_instructorProfile);

        btnEdit = findViewById(R.id.ivEdit_instructorProfile);
        btnExit = findViewById(R.id.btnExit_instructorProfile);
        btnCancel = findViewById(R.id.btnCancel_instructorProfile);
        btnSave = findViewById(R.id.btnSave_instructorProfile);

        tvName = findViewById(R.id.tvName_instructorProfile);
        tvCarInfo = findViewById(R.id.tvCarInfo_instructorProfile);

        etCar = findViewById(R.id.etCar_instructorProfile);
        etCarColor = findViewById(R.id.etCarColor_instructorProfile);
        etCarPlate = findViewById(R.id.etCarPlate_instructorProfile);

        navStudents = findViewById(R.id.navStudents_instructorProfile);
        navLessons = findViewById(R.id.navLessons_instructorProfile);
        //перейти в список студентов
        navStudents.setOnClickListener(v -> {
            Intent i = new Intent(this, InstructorStudentListActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });
        //перейти в календарь
        navLessons.setOnClickListener(v -> {
            Intent i = new Intent(this, InstructorCalendarActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });
        //выйти
        btnExit.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        //редактировать инфу об автомобиле
        btnEdit.setOnClickListener(v ->{
            openOverlay();
        });
        //закрыть оверлэй редактирования при нажатии на затемнение
        dim.setOnClickListener(v -> {
            closeOvaerlay();
        });
        card .setOnClickListener(v -> {});
        //закрыть оверлэй редактирования  кнопка отмен
        btnCancel.setOnClickListener(v -> {
            closeOvaerlay();
        });
        //закрыть и сохранить редактирование
        btnSave.setOnClickListener(v -> {
            String car = etCar.getText().toString().trim();
            String color = etCarColor.getText().toString().trim();
            String plate = etCarPlate.getText().toString().trim();

            String info = (color.isEmpty() ? "" : color + " ") + (car.isEmpty() ? "" : car + " ") + (plate.isEmpty() ? "" : plate);
            tvCarInfo.setText(info.trim().isEmpty() ? "-" : info);
            closeOvaerlay();

        });






    }

    private void openOverlay(){
        overlay.setVisibility(View.VISIBLE);
    }
    private void closeOvaerlay(){
        overlay.setVisibility(View.GONE);
    }

}