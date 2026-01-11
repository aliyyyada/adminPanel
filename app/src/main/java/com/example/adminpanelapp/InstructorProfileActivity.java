package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.dto.InstructorMeResponse;
import com.example.adminpanelapp.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InstructorProfileActivity extends AppCompatActivity {

    private View overlay;
    private View dim, card;
    private ImageView btnEdit;
    private Button btnExit, btnCancel, btnSave;
    private TextView tvName, tvCarInfo;
    private EditText etCar, etCarColor, etCarPlate;

    private ImageView navStudents, navLessons, navProfile;

    private InstructorMeResponse me;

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

        loadProfile();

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

            saveCarToServer(car, color, plate);


        });






    }

    private void openOverlay(){
        overlay.setVisibility(View.VISIBLE);
    }
    private void closeOvaerlay(){
        overlay.setVisibility(View.GONE);
    }
    private void loadProfile() {
        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует", Toast.LENGTH_LONG).show();
            return;
        }

        ApiClient.getInstructorApi().me("Bearer " + token).enqueue(new retrofit2.Callback<com.example.adminpanelapp.dto.InstructorMeResponse>() {
            @Override
            public void onResponse(Call<InstructorMeResponse> call,
                                   Response<InstructorMeResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(InstructorProfileActivity.this,
                            "Не удалось загрузить профиль: " + response.code(),
                            Toast.LENGTH_LONG).show();
                    return;
                }

                me = response.body();

                tvName.setText(me.fullName().isEmpty() ? "Профиль" : me.fullName());
                tvCarInfo.setText(formatCarInfo(me.carColor, me.carModel, me.carPlate));


                etCar.setText(me.carModel == null ? "" : me.carModel);
                etCarColor.setText(me.carColor == null ? "" : me.carColor);
                etCarPlate.setText(me.carPlate == null ? "" : me.carPlate);
            }

            @Override
            public void onFailure(Call<com.example.adminpanelapp.dto.InstructorMeResponse> call, Throwable t) {
                Toast.makeText(InstructorProfileActivity.this,
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private String formatCarInfo(String color, String model, String plate) {
        String c = (color == null) ? "" : color.trim();
        String m = (model == null) ? "" : model.trim();
        String p = (plate == null) ? "" : plate.trim();

        String info = (c.isEmpty() ? "" : c + " ") + (m.isEmpty() ? "" : m + " ") + (p.isEmpty() ? "" : p);
        info = info.trim();
        return info.isEmpty() ? "-" : info;
    }
    private void saveCarToServer(String car, String color, String plate) {
        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует", Toast.LENGTH_LONG).show();
            return;
        }

        com.example.adminpanelapp.dto.UpdateInstructorCarRequest req =
                new com.example.adminpanelapp.dto.UpdateInstructorCarRequest(car, color, plate);

        ApiClient.getInstructorApi().updateCar("Bearer " + token, req)
                .enqueue(new Callback<InstructorMeResponse>() {
                    @Override
                    public void onResponse(Call<com.example.adminpanelapp.dto.InstructorMeResponse> call,
                                           Response<com.example.adminpanelapp.dto.InstructorMeResponse> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(InstructorProfileActivity.this,
                                    "Не удалось сохранить: " + response.code(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        me = response.body();
                        tvCarInfo.setText(formatCarInfo(me.carColor, me.carModel, me.carPlate));
                        closeOvaerlay();
                        Toast.makeText(InstructorProfileActivity.this, "Сохранено", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Call<com.example.adminpanelapp.dto.InstructorMeResponse> call, Throwable t) {
                        Toast.makeText(InstructorProfileActivity.this,
                                "Ошибка сети: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }


}