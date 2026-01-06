package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdminStudentListActivity extends AppCompatActivity {
    private RecyclerView rv;
    private StudentAdapter adapter;
    private final ArrayList<Student> students = new ArrayList<>();
    private final List<String> instructors = new ArrayList<>();
    private ArrayAdapter<String> spinnerAdapter;

    private FrameLayout editOverlay;
    private View dimView;
    private EditText etLastName, etFirstName, etPatronymic, etHours;
    private RadioGroup rgKpp;
    private RadioButton rbMkpp, rbAkpp;
    private Button btnCancel, btnSave;
    private Spinner spInstructor;
    private ImageView navList, navProfile;
    private int editingPos = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_admin_student_list);

        rv = findViewById(R.id.rvStudents_SL_admin);
        editOverlay = findViewById(R.id.editOverlay_SL_admin);
        dimView = findViewById(R.id.dimView_SL_admin);

        etLastName = findViewById(R.id.etLastName_SL_admin);
        etFirstName = findViewById(R.id.etFirstName_SL_admin);
        etPatronymic = findViewById(R.id.etPatronymic_SL_admin);
        etHours = findViewById(R.id.etHours_SL_admin);
        //etInstructor = findViewById(R.id.etInstructor_SL_admin);

        spInstructor = findViewById(R.id.spInstructor_SL_admin);

        rgKpp = findViewById(R.id.rgKpp_SL_admin);
        rbMkpp = findViewById(R.id.rbMkpp_SL_admin);
        rbAkpp = findViewById(R.id.rbAkpp_SL_admin);

        btnCancel = findViewById(R.id.btnCancel_SL_admin);
        btnSave = findViewById(R.id.btnSave_SL_admin);

        navList = findViewById(R.id.navList);
        navProfile = findViewById(R.id.navProfile);

        navProfile.setSelected(false);
        navList.setSelected(true);

        navProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, AdminProfileActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });

        //demo
        loadInstructors();
        spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                instructors
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spInstructor.setAdapter(spinnerAdapter);

        students.add(new Student("Иванов", "Иван", "Иванович", "Сидоров А.А.",42 ,true));
        students.add(new Student("Петров", "Пётр", "Петрович", "Сидоров А.А.",23, false));
        students.add(new Student("Смирнова", "Анна", "Олеговна", "Иванов И.И.",10, true));

        adapter = new StudentAdapter(students, position -> openEditor(position));
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnCancel.setOnClickListener(v -> closeEditor());
        dimView.setOnClickListener(v -> closeEditor());

        btnSave.setOnClickListener(v -> {
            if (editingPos < 0) return;

            Student s = students.get(editingPos);
            s.lastName = etLastName.getText().toString().trim();
            s.firstName = etFirstName.getText().toString().trim();
            s.patronymic = etPatronymic.getText().toString().trim();
            s.instructor = spInstructor.getSelectedItem().toString().trim();
            s.hours = Integer.parseInt(etHours.getText().toString().trim());
            s.isMkpp = (rgKpp.getCheckedRadioButtonId() == R.id.rbMkpp_SL_admin);

            adapter.notifyItemChanged(editingPos);
            closeEditor();
        });
    }

    private void openEditor(int position) {
        editingPos = position;
        Student s = students.get(position);

        etLastName.setText(s.lastName);
        etFirstName.setText(s.firstName);
        etPatronymic.setText(s.patronymic);
        etHours.setText(String.valueOf(s.hours));
        //etInstructor.setText(s.instructor);

        int instructorPosition = spinnerAdapter.getPosition(s.instructor);
        if (instructorPosition >= 0) {
            spInstructor.setSelection(instructorPosition);
        } else {
            spInstructor.setSelection(0);
        }

        if (s.isMkpp) rbMkpp.setChecked(true);
        else rbAkpp.setChecked(true);

        editOverlay.setVisibility(View.VISIBLE);
    }

    private void closeEditor() {
        editingPos = -1;
        editOverlay.setVisibility(View.INVISIBLE);

    }

    private void loadInstructors() {
        instructors.clear();
        instructors.add("Сидоров А.А.");
        instructors.add("Иванов И.И.");
        instructors.add("Петров П.П.");
        instructors.add("Смирнов С.С.");
        instructors.add("Кузнецов К.К.");

        if (spinnerAdapter != null) {
            spinnerAdapter.notifyDataSetChanged();
        }
    }


}