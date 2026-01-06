package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
}