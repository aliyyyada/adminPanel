package com.example.adminpanelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.api.InstructorApi;
import com.example.adminpanelapp.dto.StudentListItemResponse;
import com.example.adminpanelapp.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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
        students = new ArrayList<>();
        adapter = new StudentCardForInstructorAdapter(students);
        rv.setAdapter(adapter);
        loadStudentsFromServer();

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
    private void loadStudentsFromServer() {
        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует", Toast.LENGTH_LONG).show();
            return;
        }

        InstructorApi api = ApiClient.getInstructorApi();
        api.getMyStudents("Bearer " + token)
                .enqueue(new Callback<List<StudentListItemResponse>>() {
                    @Override
                    public void onResponse(Call<List<StudentListItemResponse>> call,
                                           Response<List<StudentListItemResponse>> response) {

                        if (!response.isSuccessful()) {
                            Toast.makeText(
                                    InstructorStudentListActivity.this,
                                    "Ошибка загрузки студентов: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }
                        List<StudentListItemResponse> body = response.body();
                        if (body == null) {
                            Toast.makeText(
                                    InstructorStudentListActivity.this,
                                    "Список студентов пуст",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        students.clear();
                        for (StudentListItemResponse r : body) {
                            Student s = new Student();
                            s.studentId = r.studentId;
                            s.lastName = r.lastName;
                            s.firstName = r.firstName;
                            s.patronymic = r.patronymic;
                            s.phone = r.phoneNumber;
                            s.hours = r.hours;
                            s.typeKPP = r.kppType;
                            s.isMkpp = r.kppType != null
                                    && r.kppType.equalsIgnoreCase("mkpp");

                            students.add(s);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Call<List<StudentListItemResponse>> call, Throwable t) {
                        Toast.makeText(
                                InstructorStudentListActivity.this,
                                "Ошибка сети: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

}