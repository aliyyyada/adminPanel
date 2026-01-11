package com.example.adminpanelapp.dto;

public class InstructorMeResponse {
    public long instructorId;

    public long userId;
    public String lastName;
    public String firstName;
    public String patronymic;
    public String phoneNumber;

    public String carModel;
    public String carColor;
    public String carPlate;

    public String typeKpp;

    public String fullName() {
        String ln = lastName == null ? "" : lastName;
        String fn = firstName == null ? "" : firstName;
        String pn = patronymic == null ? "" : patronymic;
        return (ln + " " + fn + " " + pn).trim();
    }
}
