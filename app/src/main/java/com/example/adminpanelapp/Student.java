package com.example.adminpanelapp;

public class Student {
    public long studentId;
    public Long instructorId;
    public String lastName;
    public String firstName;
    public String patronymic;
    public String instructor;
    public int hours;
    public String phone;
    public String typeKPP;
    public boolean isMkpp; // true=МКПП, false=АКПП

    public Student(String lastName, String firstName, String patronymic, String instructor, int hours,  boolean isMkpp) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.patronymic = patronymic;
        this.instructor = instructor;
        this.hours = hours;
        this.isMkpp = isMkpp;
    }
    public Student(String lastName, String firstName, String patronymic, String phone,  boolean isMkpp, int hours) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.patronymic = patronymic;
        this.phone = phone;

        this.hours = hours;
        this.isMkpp = isMkpp;
    }

    public Student(String lastName, String firstName, String patronymic, String phone,  String typeKPP, int hours){
        this.lastName = lastName;
        this.firstName = firstName;
        this.patronymic = patronymic;
        this.phone = phone;

        this.hours = hours;
        this.typeKPP = typeKPP;
    }
    public Student(long studentId, String lastName, String firstName, String patronymic, int hours, Long instructorId, String instructor, boolean isMkpp){
        this.studentId=studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.patronymic = patronymic;
        this.hours = hours;
        this.instructor = instructor;
        this.instructorId = instructorId;
        this.isMkpp = isMkpp;
    }

    public Student(){}

    public String shortName() {
        String f = (firstName != null && !firstName.isEmpty()) ? (firstName.charAt(0) + ".") : "";
        String p = (patronymic != null && !patronymic.isEmpty()) ? (patronymic.charAt(0) + ".") : "";
        return lastName + " " + f + p;
    }

    public String getPhone(){
        return phone;
    }

    public int getHours(){
        return hours;
    }
    public boolean getIsMkpp(){
        return isMkpp;
    }
}
