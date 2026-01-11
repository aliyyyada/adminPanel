package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.adminpanelapp.api.AdminApi;
import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.dto.InstructorShortResponse;
import com.example.adminpanelapp.dto.StudentListItemResponse;
import com.example.adminpanelapp.dto.UpdateStudentRequest;
import com.example.adminpanelapp.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminStudentListActivity extends AppCompatActivity {
    private RecyclerView rv;
    private StudentAdapter adapter;
    private final ArrayList<Student> students = new ArrayList<>();
    private final List<String> instructorNames = new ArrayList<>();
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
    private AdminApi api;
    private EditText etSearch;
    private final ArrayList<Student> allStudents = new ArrayList<>();


    private final List<InstructorShortResponse> instructorObjects = new ArrayList<>();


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


        etSearch = findViewById(R.id.etSearch_SL_admin);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applySearchFilter(s == null ? "" : s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });



        navProfile.setSelected(false);
        navList.setSelected(true);

        navProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, AdminProfileActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });

        //demo
        /*
        loadInstructors();
        students.add(new Student("Иванов", "Иван", "Иванович", "Сидоров А.А.",42 ,true));
        students.add(new Student("Петров", "Пётр", "Петрович", "Сидоров А.А.",23, false));
        students.add(new Student("Смирнова", "Анна", "Олеговна", "Иванов И.И.",10, true));
         */





        adapter = new StudentAdapter(students, position -> openEditor(position));
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        api = ApiClient.getRetrofit().create(AdminApi.class);
        //api = ApiClient.getRetrofit(this).create(AdminApi.class);
        loadInstructorsFromServer();
        loadStudentsFromServer();

        btnCancel.setOnClickListener(v -> closeEditor());
        dimView.setOnClickListener(v -> closeEditor());

        btnSave.setOnClickListener(v -> {
            if (editingPos < 0) return;

            Student s = students.get(editingPos);

            UpdateStudentRequest req = new UpdateStudentRequest();
            req.lastName = etLastName.getText().toString().trim();
            req.firstName = etFirstName.getText().toString().trim();
            req.patronymic = etPatronymic.getText().toString().trim();

            String hoursText = etHours.getText().toString().trim();
            req.hours = hoursText.isEmpty() ? 0 : Integer.parseInt(hoursText);

            req.kppType = (rgKpp.getCheckedRadioButtonId() == R.id.rbMkpp_SL_admin) ? "MKPP" : "AKPP";

            int sel = spInstructor.getSelectedItemPosition();
            if (sel == 0) {
                req.instructorId = null; // "Не назначен"
            } else {
                InstructorShortResponse ins = instructorObjects.get(sel - 1);
                req.instructorId = ins.instructorId;
            }
            String token = SessionManager.token(this);
            api.updateStudent("Bearer " + token, s.studentId, req).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {

                    if (!response.isSuccessful()) {
                        Toast.makeText(AdminStudentListActivity.this,
                                "Ошибка сохранения: " + response.code(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }


                    closeEditor();
                    loadStudentsFromServer();
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(AdminStudentListActivity.this,
                            "Сеть/сервер недоступен: " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });

        });
    }

    private void openEditor(int position) {
        editingPos = position;
        Student s = students.get(position);

        etLastName.setText(s.lastName);
        etFirstName.setText(s.firstName);
        etPatronymic.setText(s.patronymic);
        etHours.setText(String.valueOf(s.hours));

        int spinnerPos = 0; // по умолчанию "Не назначен"
        if (s.instructorId != null) {
            for (int i = 0; i < instructorObjects.size(); i++) {
                if (instructorObjects.get(i).instructorId == s.instructorId) {
                    spinnerPos = i + 1; // +1 из-за "Не назначен"
                    break;
                }
            }
        }
        spInstructor.setSelection(spinnerPos);

        if (s.isMkpp) rbMkpp.setChecked(true);
        else rbAkpp.setChecked(true);

        editOverlay.setVisibility(View.VISIBLE);
    }

    private void closeEditor() {
        editingPos = -1;
        editOverlay.setVisibility(View.INVISIBLE);

    }
/*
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
    }*/

    private void loadStudentsFromServer() {
        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует — перелогинься", Toast.LENGTH_LONG).show();
            return;
        }
        api.getStudents("Bearer " + token).enqueue(new Callback<List<StudentListItemResponse>>() {
            @Override
            public void onResponse(Call<List<StudentListItemResponse>> call, Response<List<StudentListItemResponse>> response) {

                if (!response.isSuccessful()) {
                    Toast.makeText(AdminStudentListActivity.this,
                            "getStudents ошибка: " + response.code(),
                            Toast.LENGTH_LONG).show();
                    return;
                }

                List<StudentListItemResponse> body = response.body();
                if (body == null) {
                    Toast.makeText(AdminStudentListActivity.this,
                            "getStudents: body == null",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                students.clear();
                for (StudentListItemResponse r : response.body()) {
                    Student s = new Student();
                    s.studentId = r.studentId;
                    s.lastName = r.lastName;
                    s.firstName = r.firstName;
                    s.patronymic = r.patronymic;
                    s.hours = r.hours;

                    s.instructorId = r.instructorId;
                    s.instructor = (r.instructorName == null ? "Не назначен" : r.instructorName);

                    s.isMkpp = "MKPP".equalsIgnoreCase(r.kppType);

                    students.add(s);
                    allStudents.add(s);
                }


                //adapter.notifyDataSetChanged();
                applySearchFilter(etSearch == null ? "" : etSearch.getText().toString());


            }

            @Override
            public void onFailure(Call<List<StudentListItemResponse>> call, Throwable t) {
                //TODO: сделать Toast(t.getMessage())
            }
        });
    }

    private void loadInstructorsFromServer() {
        String token = SessionManager.token(this);
        api.getInstructors("Bearer " + token).enqueue(new Callback<List<InstructorShortResponse>>() {
            @Override
            public void onResponse(Call<List<InstructorShortResponse>> call,
                                   Response<List<InstructorShortResponse>> response) {
                if (!response.isSuccessful() || response.body() == null) return;

                instructorObjects.clear();
                instructorObjects.addAll(response.body());

                instructorNames.clear();
                instructorNames.add("Не назначен"); // позиция 0
                for (InstructorShortResponse i : instructorObjects) {
                    instructorNames.add(i.fullName); // позиции 1..N
                }

                if (spinnerAdapter == null) {
                    spinnerAdapter = new ArrayAdapter<>(
                            AdminStudentListActivity.this,
                            android.R.layout.simple_spinner_item,
                            instructorNames
                    );
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spInstructor.setAdapter(spinnerAdapter);
                } else {
                    spinnerAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<InstructorShortResponse>> call, Throwable t) {
            }
        });
    }

    private void applySearchFilter(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();

        students.clear();

        if (q.isEmpty()) {
            students.addAll(allStudents);
        } else {
            for (Student s : allStudents) {
                String fullName = (safe(s.lastName) + " " + safe(s.firstName) + " " + safe(s.patronymic)).trim();
                String instructor = safe(s.instructor);
                String phone = safe(s.phone);

                if (fullName.toLowerCase().contains(q)
                        || instructor.toLowerCase().contains(q)
                        || phone.toLowerCase().contains(q)) {
                    students.add(s);
                }
            }
        }

        adapter.notifyDataSetChanged();
    }

    private String safe(String v) {
        return v == null ? "" : v;
    }





}