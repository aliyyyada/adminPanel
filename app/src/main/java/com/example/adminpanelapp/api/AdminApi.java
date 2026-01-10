package com.example.adminpanelapp.api;

import com.example.adminpanelapp.dto.InstructorShortResponse;
import com.example.adminpanelapp.dto.MeResponse;
import com.example.adminpanelapp.dto.StudentListItemResponse;
import com.example.adminpanelapp.dto.UpdateStudentRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface AdminApi {
    @GET("/api/admin/students")
    Call<List<StudentListItemResponse>> getStudents(@Header("Authorization") String bearer);

    @GET("/api/admin/instructors")
    Call<List<InstructorShortResponse>> getInstructors(@Header("Authorization") String bearer);

    @PUT("/api/admin/students/{id}")
    Call<Void> updateStudent(
            @Header("Authorization") String bearer,
            @Path("id") long studentId,
            @Body UpdateStudentRequest body
    );
}
