package com.university.aid.model;

import java.math.BigDecimal;

public class Student {
    private int studentId;
    private String firstName;
    private String lastName;
    private String email;
    private String major;
    private double gpa;
    private BigDecimal familyIncome;
    private BigDecimal costOfAttendance;
    private int enrollmentYear;
    private String username;
    private String password;

    public Student() {
    }

    public Student(int studentId, String firstName, String lastName, String email,
            String major, double gpa, BigDecimal familyIncome,
            BigDecimal costOfAttendance, int enrollmentYear,
            String username, String password) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.major = major;
        this.gpa = gpa;
        this.familyIncome = familyIncome;
        this.costOfAttendance = costOfAttendance;
        this.enrollmentYear = enrollmentYear;
        this.username = username;
        this.password = password;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    public BigDecimal getFamilyIncome() {
        return familyIncome;
    }

    public void setFamilyIncome(BigDecimal familyIncome) {
        this.familyIncome = familyIncome;
    }

    public BigDecimal getCostOfAttendance() {
        return costOfAttendance;
    }

    public void setCostOfAttendance(BigDecimal costOfAttendance) {
        this.costOfAttendance = costOfAttendance;
    }

    public int getEnrollmentYear() {
        return enrollmentYear;
    }

    public void setEnrollmentYear(int enrollmentYear) {
        this.enrollmentYear = enrollmentYear;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "[" + studentId + "] " + getFullName();
    }
}