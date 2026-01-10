package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.dto.AuthResponse;
import com.example.adminpanelapp.dto.RegisterRequest;
import com.example.adminpanelapp.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrationActivity extends AppCompatActivity {
    private EditText surnameET, nameET, patronymicET, phoneET, passET, retryPassET;
    private RadioGroup rgRole;
    private Button registerBtn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        surnameET = findViewById(R.id.surnameET_reg);
        nameET = findViewById(R.id.nameET_reg);
        patronymicET = findViewById(R.id.patronymicET_reg);
        phoneET = findViewById(R.id.phone_numberET_reg);
        passET = findViewById(R.id.passwordET_reg);
        retryPassET = findViewById(R.id.retry_passwordET_reg);
        rgRole = findViewById(R.id.rgRole_reg);

        registerBtn = findViewById(R.id.register_btn);

        registerBtn.setOnClickListener(v -> {
            String lastName = txt(surnameET);
            String firstName = txt(nameET);
            String patronymic = txt(patronymicET);
            String phone = txt(phoneET).replaceAll("[^0-9]", ""); // оставим цифры
            String pass = txt(passET);
            String retry = txt(retryPassET);

            if (lastName.isEmpty() || firstName.isEmpty() || phone.isEmpty() || pass.isEmpty() || retry.isEmpty()) {
                toast("Заполните все поля");
                return;
            }
            if (!pass.equals(retry)) {
                toast("Пароли не совпадают");
                return;
            }
            if (phone.length() != 11) {
                toast("Телефон должен быть в формате 11 цифр, например 79990001122");
                return;
            }

            String role = "admin";
            int checkedId = rgRole.getCheckedRadioButtonId();
            if (checkedId == R.id.rbInstructor) role = "instructor";

            RegisterRequest req = new RegisterRequest();
            req.lastName = lastName;
            req.firstName = firstName;
            req.patronymic = patronymic;
            req.phoneNumber = phone;
            req.password = pass;
            req.role = role;

            ApiClient.getApi().register(req).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (!response.isSuccessful() || response.body() == null) {
                        toast("Ошибка регистрации: " + response.code());
                        return;
                    }
                    AuthResponse auth = response.body();
                    SessionManager.save(RegistrationActivity.this, auth.token, auth.role);
                    toast("Регистрация успешна");

                    // сразу на нужный экран
                    if ("admin".equals(auth.role)) {
                        startActivity(new Intent(RegistrationActivity.this, AdminStudentListActivity.class));
                    } else {
                        startActivity(new Intent(RegistrationActivity.this, InstructorStudentListActivity.class));
                    }
                    finish();
                }
                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    toast("Ошибка сети: " + t.getMessage());
                }
            });
        });
    }

    private String txt(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();


    }
}