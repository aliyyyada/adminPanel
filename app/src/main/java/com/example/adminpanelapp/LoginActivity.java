package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.dto.AuthResponse;
import com.example.adminpanelapp.dto.LoginRequest;
import com.example.adminpanelapp.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText phone_number_input_login, password_input_login;
    private TextView reg_TV_login;
    private Button login_btn;

    private static final String TEST_ADMIN_PHONE = "79990001122";
    private static final String TEST_INSTRUCTOR_PHONE = "79990002233";
    private static final String TEST_ADMIN_PASSWORD = "123";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_activity);

        phone_number_input_login = findViewById(R.id.phone_number_input_login);
        password_input_login = findViewById(R.id.password_input_login);
        reg_TV_login = findViewById(R.id.reg_TV_login);
        login_btn = findViewById(R.id.login_btn);


        login_btn.setOnClickListener(v ->{
            String phone = phone_number_input_login.getText() == null? "":phone_number_input_login.getText().toString();
            String password = password_input_login.getText() == null? "": password_input_login.getText().toString();

            if (phone.isEmpty()){
                Toast.makeText(this, "Введите номер телефона.", Toast.LENGTH_SHORT).show();
            }

            if (password.isEmpty()){
                Toast.makeText(this, "Введите пароль.", Toast.LENGTH_SHORT).show();
            }
            /*
            if (phone.equals(TEST_ADMIN_PHONE) && password.equals(TEST_ADMIN_PASSWORD)) {

                Toast.makeText(this, "Вход выполнен (админ)", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        LoginActivity.this,
                        AdminStudentListActivity.class
                );
                startActivity(intent);
                finish();
            }
            if (phone.equals(TEST_INSTRUCTOR_PHONE) && password.equals(TEST_ADMIN_PASSWORD)) {

                Toast.makeText(this, "Вход выполнен (инструткор)", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        LoginActivity.this,
                        InstructorStudentListActivity.class
                );
                startActivity(intent);
                finish();



            }else {
                Toast.makeText(this, "Неверный номер телефона или пароль", Toast.LENGTH_SHORT).show();
            }*/

            LoginRequest req = new LoginRequest();
            req.phoneNumber = phone;
            req.password = password;
            ApiClient.getApi().login(req).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (!response.isSuccessful() || response.body() == null){
                        Toast.makeText(LoginActivity.this, "Неверный номер телефона или пароль", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    AuthResponse auth = response.body();
                    SessionManager.save(LoginActivity.this, auth.token, auth.role);
                    if ("admin".equals(auth.role)) {
                        startActivity(new Intent(LoginActivity.this, AdminStudentListActivity.class));
                    } else if ("instructor".equals(auth.role)) {
                        startActivity(new Intent(LoginActivity.this, InstructorStudentListActivity.class));
                    } else {
                        Toast.makeText(LoginActivity.this, "Роль не поддерживается: " + auth.role, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    finish();
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    Toast.makeText(LoginActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();

                }
            });


        });

        reg_TV_login.setOnClickListener(v->{
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });
    }
}