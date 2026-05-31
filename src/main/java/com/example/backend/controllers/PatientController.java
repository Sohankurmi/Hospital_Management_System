package com.example.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.backend.models.*;
import com.example.backend.payload.request.AppointmentRequest;
import com.example.backend.payload.response.MessageResponse;
import com.example.backend.repository.*;
import com.example.backend.security.services.UserDetailsImpl;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    PatientRepository patientRepository;

    @Autowired
    DoctorRepository doctorRepository;

    @Autowired
    DiseaseRepository diseaseRepository;

    @Autowired
    AppointmentRepository appointmentRepository;

    @GetMapping("/diseases")
    public ResponseEntity<?> getAllDiseases() {
        return ResponseEntity.ok(diseaseRepository.findAll());
    }

    @GetMapping("/doctors")
    public ResponseEntity<?> getAllDoctors() {
        return ResponseEntity.ok(doctorRepository.findAll());
    }

    @PostMapping("/book-appointment")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<?> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();

        // Ensure the patient exists in the patients table
        Patient patient = patientRepository.findById(userDetails.getId()).orElseGet(() -> {
            // If patient doesn't exist in JOINED table yet (due to simple signup), create
            // entry
            // This is a safeguard if the patient registered through general signup
            // In a real app, you'd handle this better during registration
            return null;
        });

        if (patient == null) {
            // Re-fetch as User and cast/check or handle error
            // For simplicity, let's assume the user IS a patient if they have the role
            // But we need the Patient object for JPA
            // Let's improve the AuthController to create Patient/Doctor objects
            // specifically
            return ResponseEntity.status(400).body(new MessageResponse("Error: Patient profile not found."));
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Error: Doctor not found."));
        Disease disease = diseaseRepository.findById(request.getDiseaseId())
                .orElseThrow(() -> new RuntimeException("Error: Disease not found."));

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDisease(disease);
        appointment.setAppointmentDate(request.getAppointmentDate());

        appointmentRepository.save(appointment);
        return ResponseEntity.ok(new MessageResponse("Appointment booked successfully!"));
    }

    @GetMapping("/my-history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<?> getMyHistory() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        Patient patient = patientRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: Patient not found."));

        return ResponseEntity.ok(appointmentRepository.findByPatient(patient));
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<?> getProfile() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        Patient patient = patientRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: Patient not found."));
        return ResponseEntity.ok(patient);
    }
}