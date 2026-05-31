package com.example.backend.models;

import jakarta.persistence.*;

@Entity
@Table(name = "patients")
@PrimaryKeyJoinColumn(name = "userId")
public class Patient extends User {
    private String phone;
    private String address;

    @Column(columnDefinition = "TEXT")
    private String medicalHistory;

    public Patient() {
    }

    public Patient(String username, String email, String password, String phone, String address) {
        super(username, email, password);
        this.phone = phone;
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }
}