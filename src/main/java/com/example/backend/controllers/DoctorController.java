package com.example.backend.controllers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.backend.models.*;
import com.example.backend.payload.response.MessageResponse;
import com.example.backend.repository.*;
import com.example.backend.security.services.UserDetailsImpl;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @Autowired
    DoctorRepository doctorRepository;

    @Autowired
    AppointmentRepository appointmentRepository;

    @GetMapping("/my-appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> getMyAppointments() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        Doctor doctor = doctorRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: Doctor not found."));

        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
        return ResponseEntity.ok(appointments);
    }

    @PutMapping("/appointment/{id}/status")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable Long id, @RequestParam AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Appointment not found."));

        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        if (!appointment.getDoctor().getId().equals(userDetails.getId())) {
            return ResponseEntity.status(403)
                    .body(new MessageResponse("Error: Unauthorized to modify this appointment."));
        }

        appointment.setStatus(status);
        appointmentRepository.save(appointment);
        return ResponseEntity.ok(new MessageResponse("Appointment status updated to " + status));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> getStats() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        Doctor doctor = doctorRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: Doctor not found."));

        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);

        long totalAppointments = appointments.size();
        long accepted = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.ACCEPTED).count();
        BigDecimal totalEarnings = doctor.getFee().multiply(new BigDecimal(accepted));

        return ResponseEntity.ok(Map.of(
                "totalAppointments", totalAppointments,
                "acceptedAppointments", accepted,
                "totalEarnings", totalEarnings));
    }
}