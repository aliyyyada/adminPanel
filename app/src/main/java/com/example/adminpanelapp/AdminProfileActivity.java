package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.dto.MeResponse;
import com.example.adminpanelapp.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminProfileActivity extends AppCompatActivity {

    private ImageView navList, navProfile;
    private Button btnExit;
    private TextView nameTV;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_admin_profile);

        navList = findViewById(R.id.navList_adminProfile);
        navProfile = findViewById(R.id.navProfile_adminProfile);

        btnExit = findViewById(R.id.btnExit_adminProfile);
        nameTV = findViewById(R.id.name_adminProfile);
        navProfile.setSelected(true);
        navList.setSelected(false);
        loadProfile();

        navList.setOnClickListener(v -> {
            Intent i = new Intent(this, AdminStudentListActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });

        navProfile.setOnClickListener(v -> {
            navProfile.setSelected(true);
            navList.setSelected(false);
        });
        btnExit.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void loadProfile() {
        String token = SessionManager.token(this);
        ApiClient.getApi().me("Bearer " + token).enqueue(new Callback<MeResponse>() {
            @Override
            public void onResponse(Call<MeResponse> call, Response<MeResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(AdminProfileActivity.this, "Не удалось загрузить профиль" + response.code() + response.errorBody(), Toast.LENGTH_SHORT).show();
                    return;
                }

                MeResponse me = response.body();



                nameTV.setText(me.fullName().isEmpty() ? "Профиль" : me.fullName());
            }

            @Override
            public void onFailure(Call<MeResponse> call, Throwable t) {
                Toast.makeText(AdminProfileActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}