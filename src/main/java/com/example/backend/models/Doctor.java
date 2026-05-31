package com.example.backend.models;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "doctors")
@PrimaryKeyJoinColumn(name = "userId")
public class Doctor extends User {
    private String specialization;
    private BigDecimal fee;
    private String availableDays;

    public Doctor() {
    }

    public Doctor(String username, String email, String password, String specialization, BigDecimal fee,
            String availableDays) {
        super(username, email, password);
        this.specialization = specialization;
        this.fee = fee;
        this.availableDays = availableDays;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getAvailableDays() {
        return availableDays;
    }

    public void setAvailableDays(String availableDays) {
        this.availableDays = availableDays;
    }
}