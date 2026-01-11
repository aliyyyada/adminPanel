package com.example.adminpanelapp.dto;


public class UpdateInstructorCarRequest {
    public String carModel;
    public String carColor;
    public String carPlate;

    public UpdateInstructorCarRequest(String carModel, String carColor, String carPlate) {
        this.carModel = carModel;
        this.carColor = carColor;
        this.carPlate = carPlate;
    }
}