package com.example.adminpanelapp.api;

import com.example.adminpanelapp.dto.InstructorMeResponse;
import com.example.adminpanelapp.dto.StudentListItemResponse;
import com.example.adminpanelapp.dto.UpdateInstructorCarRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PUT;

public interface InstructorApi {
    @GET("/api/instructor/students")
    Call<List<StudentListItemResponse>> getMyStudents(@Header("Authorization") String bearer);

    @GET("/api/instructor/me")
    Call<InstructorMeResponse> me(@Header("Authorization") String bearer);

    @PUT("/api/instructor/car")
    Call<InstructorMeResponse> updateCar(@Header("Authorization") String bearer, @Body UpdateInstructorCarRequest req);
}